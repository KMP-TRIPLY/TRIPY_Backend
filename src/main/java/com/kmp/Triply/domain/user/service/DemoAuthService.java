package com.kmp.Triply.domain.user.service;

import com.kmp.Triply.domain.user.dto.response.TokenResponse;
import com.kmp.Triply.domain.user.entity.Role;
import com.kmp.Triply.domain.user.entity.User;
import com.kmp.Triply.domain.user.repository.RefreshTokenRepository;
import com.kmp.Triply.domain.user.repository.UserRepository;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 심사·체험용 계정 발급.
 *
 * <p>공모전 심사위원은 소셜 계정으로 가입하지 않고, 충청 현장에 갈 수도 없다.
 * 버튼 한 번으로 체험 계정을 받아 GPS 인증 없이 게임 흐름 전체를 볼 수 있게 한다.
 * 심사위원끼리 기록이 섞이지 않도록 누를 때마다 새 계정을 만든다.
 *
 * <p>운영 데이터 보호:
 * <ul>
 *   <li>{@code triply.demo.enabled} 가 꺼져 있으면 발급하지 않는다 (기본 꺼짐).</li>
 *   <li>IP 마다 시간당 발급 수를 제한한다.</li>
 *   <li>체험 계정은 코스 랭킹·쿠폰에서 빠지고, 일반 사용자의 방에 들어갈 수 없다.</li>
 *   <li>일정 시간이 지나면 탈퇴 처리해 남지 않게 한다.</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DemoAuthService {

    private static final String RATE_LIMIT_KEY_PREFIX = "demo:login:";
    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthService authService;
    private final StringRedisTemplate redisTemplate;

    @Value("${triply.demo.enabled:false}")
    private boolean enabled;

    @Value("${triply.demo.max-per-ip-per-hour:20}")
    private long maxPerIpPerHour;

    @Value("${triply.demo.expire-hours:24}")
    private long expireHours;

    /** 공모전 등록 양식이 정한 테스트 계정 아이디. "openapi@메일도메인" 형식도 받는다. */
    @Value("${triply.demo.test-login-id:openapi}")
    private String testLoginId;

    @Value("${triply.demo.test-login-password:2026openapi!}")
    private String testLoginPassword;

    /**
     * 공모전 테스트 계정 로그인. 심사 사전 점검은 아이디·비밀번호로 로그인하므로 그 형식을 받는다.
     *
     * <p>계정 하나를 모든 심사위원이 같이 쓰면 게임이 한 계정에 묶여 서로 섞인다
     * (한 계정은 진행 중인 게임이 하나뿐이다). 그래서 아이디·비밀번호가 맞으면
     * 체험 버튼과 똑같이 로그인할 때마다 새 체험 계정을 만들어 준다 — 동시 접속해도 각자 따로 진행된다.
     */
    @Transactional
    public TokenResponse testAccountLogin(String loginId, String password, String clientIp) {
        if (!enabled) {
            throw new CustomException(ErrorCode.DEMO_LOGIN_DISABLED);
        }
        if (!matchesTestAccount(loginId, password, testLoginId, testLoginPassword)) {
            throw new CustomException(ErrorCode.INVALID_TEST_ACCOUNT);
        }
        return login(clientIp);
    }

    static boolean matchesTestAccount(String loginId, String password, String expectedId, String expectedPassword) {
        if (loginId == null || password == null || expectedId == null || expectedId.isBlank()) {
            return false;
        }
        String id = loginId.trim().toLowerCase(Locale.ROOT);
        String wanted = expectedId.trim().toLowerCase(Locale.ROOT);
        boolean idOk = id.equals(wanted) || id.startsWith(wanted + "@");
        boolean passwordOk = MessageDigest.isEqual(
                password.getBytes(StandardCharsets.UTF_8), expectedPassword.getBytes(StandardCharsets.UTF_8));
        return idOk && passwordOk;
    }

    @Transactional
    public TokenResponse login(String clientIp) {
        if (!enabled) {
            throw new CustomException(ErrorCode.DEMO_LOGIN_DISABLED);
        }
        checkRateLimit(clientIp);

        String key = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        User user = userRepository.save(User.demo(key, demoNickname()));
        log.info("[demo] 체험 계정 발급 userId={}", user.getId());
        return authService.issueTokens(user);
    }

    /**
     * 오래된 체험 계정 정리. 지우지 않고 탈퇴 처리만 한다 — 게임 기록이 user_id 를 참조한다.
     * 탈퇴 처리된 계정의 토큰은 JwtAuthenticationFilter 가 받아주지 않는다.
     */
    @Scheduled(fixedDelayString = "${triply.demo.cleanup-check-delay-ms:3600000}")
    @Transactional
    public void expireOldDemoUsers() {
        if (expireHours <= 0) {
            return;
        }
        List<User> expired = userRepository.findAllByRoleAndDeletedAtIsNullAndCreatedAtBefore(
                Role.DEMO, LocalDateTime.now().minusHours(expireHours));
        for (User user : expired) {
            refreshTokenRepository.deleteByUserId(user.getId());
            user.softDelete();
            user.releaseSocialIdentity();
        }
        if (!expired.isEmpty()) {
            log.info("[demo] 체험 계정 {}개 정리", expired.size());
        }
    }

    private void checkRateLimit(String clientIp) {
        if (maxPerIpPerHour <= 0) {
            return;
        }
        String key = RATE_LIMIT_KEY_PREFIX + clientIp;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, RATE_LIMIT_WINDOW);
        }
        if (count != null && count > maxPerIpPerHour) {
            throw new CustomException(ErrorCode.DEMO_LOGIN_TOO_MANY);
        }
    }

    static String demoNickname() {
        return "심사위원 " + ThreadLocalRandom.current().nextInt(1000, 10000);
    }
}
