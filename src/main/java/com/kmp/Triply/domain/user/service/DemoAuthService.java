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

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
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
