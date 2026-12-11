package com.kmp.Triply.domain.user.service;

import com.kmp.Triply.domain.user.dto.response.TokenResponse;
import com.kmp.Triply.domain.user.entity.Role;
import com.kmp.Triply.domain.user.entity.SocialProvider;
import com.kmp.Triply.domain.user.entity.User;
import com.kmp.Triply.domain.user.repository.RefreshTokenRepository;
import com.kmp.Triply.domain.user.repository.UserRepository;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DemoAuthServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final RefreshTokenRepository refreshTokenRepository = mock(RefreshTokenRepository.class);
    private final AuthService authService = mock(AuthService.class);
    private final StringRedisTemplate redisTemplate = mock(StringRedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final ValueOperations<String, String> valueOps = mock(ValueOperations.class);

    private DemoAuthService service(boolean enabled) {
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        DemoAuthService service = new DemoAuthService(userRepository, refreshTokenRepository, authService, redisTemplate);
        ReflectionTestUtils.setField(service, "enabled", enabled);
        ReflectionTestUtils.setField(service, "maxPerIpPerHour", 3L);
        ReflectionTestUtils.setField(service, "expireHours", 24L);
        return service;
    }

    @Test
    void 꺼져_있으면_체험_계정을_만들지_않는다() {
        assertThatThrownBy(() -> service(false).login("1.2.3.4"))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEMO_LOGIN_DISABLED);
        verify(userRepository, never()).save(any());
    }

    @Test
    void 누를_때마다_새_체험_계정을_만들어_토큰을_준다() {
        DemoAuthService service = service(true);
        when(valueOps.increment("demo:login:1.2.3.4")).thenReturn(1L);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TokenResponse token = TokenResponse.of("access", "refresh", 100);
        when(authService.issueTokens(any(User.class))).thenReturn(token);

        assertThat(service.login("1.2.3.4")).isSameAs(token);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        User user = saved.getValue();
        assertThat(user.getRole()).isEqualTo(Role.DEMO);
        assertThat(user.getSocialProvider()).isEqualTo(SocialProvider.DEMO);
        assertThat(user.getEmail()).endsWith("@triply.invalid");
        assertThat(user.getNickname()).startsWith("심사위원");
    }

    @Test
    void 같은_IP에서_한도를_넘으면_막는다() {
        DemoAuthService service = service(true);
        when(valueOps.increment(anyString())).thenReturn(4L);

        assertThatThrownBy(() -> service.login("1.2.3.4"))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEMO_LOGIN_TOO_MANY);
        verify(userRepository, never()).save(any());
    }

    @Test
    void 오래된_체험_계정은_탈퇴_처리한다() {
        DemoAuthService service = service(true);
        User old = User.demo("old", "심사위원 1111");
        ReflectionTestUtils.setField(old, "id", 7L);
        when(userRepository.findAllByRoleAndDeletedAtIsNullAndCreatedAtBefore(eq(Role.DEMO), any(LocalDateTime.class)))
                .thenReturn(List.of(old));

        service.expireOldDemoUsers();

        assertThat(old.isDeleted()).isTrue();
        assertThat(old.getEmail()).isEqualTo("withdrawn_7@triply.invalid");
        verify(refreshTokenRepository).deleteByUserId(7L);
    }
}
