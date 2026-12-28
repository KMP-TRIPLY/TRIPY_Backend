package com.kmp.Triply.domain.user.controller;

import com.kmp.Triply.domain.user.dto.request.TestAccountLoginRequest;
import com.kmp.Triply.domain.user.dto.request.TokenRefreshRequest;
import com.kmp.Triply.domain.user.dto.response.TokenResponse;
import com.kmp.Triply.domain.user.service.AuthService;
import com.kmp.Triply.domain.user.service.DemoAuthService;
import com.kmp.Triply.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = """
        인증/인가 API

        소셜 로그인은 Spring Security OAuth2Login 필터가 처리하며 아래 진입점은 Swagger에 노출되지 않습니다. 브라우저로 직접 접근하세요.
        - GET /oauth2/authorization/kakao
        - GET /oauth2/authorization/naver
        - GET /oauth2/authorization/google

        로그인 성공 시 {app.oauth2.redirect-uri}?access_token=...&refresh_token=... 로 리다이렉트됩니다.
        """)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final DemoAuthService demoAuthService;

    @Operation(summary = "심사위원·체험 계정으로 시작", description = """
            소셜 가입 없이 체험 계정을 새로 만들고 토큰을 발급합니다.
            체험 계정은 스팟 도착 시 skipGps=true 로 현장 GPS 인증을 건너뛸 수 있습니다.
            코스 랭킹·쿠폰에서 제외되고, 일반 사용자의 방에는 들어갈 수 없으며, 24시간 뒤 정리됩니다.
            서버 설정 triply.demo.enabled 가 꺼져 있으면 404 입니다.
            """)
    @PostMapping("/demo")
    public ResponseEntity<ApiResponse<TokenResponse>> demoLogin(HttpServletRequest request) {
        // server.forward-headers-strategy=framework 라 프록시 뒤에서도 실제 접속 IP 가 들어온다.
        return ResponseEntity.ok(ApiResponse.ok(demoAuthService.login(request.getRemoteAddr())));
    }

    @Operation(summary = "공모전 테스트 계정 로그인", description = """
            공모전 심사용 테스트 계정(아이디 openapi, 비밀번호 2026openapi!)으로 로그인합니다.
            맞으면 체험 계정 시작과 똑같이 로그인할 때마다 새 체험 계정을 만들어 토큰을 발급합니다 —
            여러 심사위원이 같은 아이디로 동시에 로그인해도 게임이 섞이지 않습니다.
            틀리면 401, 체험 모드가 꺼져 있으면 404 입니다.
            """)
    @PostMapping("/test-login")
    public ResponseEntity<ApiResponse<TokenResponse>> testAccountLogin(
            @Valid @RequestBody TestAccountLoginRequest body, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(demoAuthService.testAccountLogin(
                body.getLoginId(), body.getPassword(), request.getRemoteAddr())));
    }

    @Operation(summary = "액세스 토큰 재발급", description = "리프레시 토큰으로 새 액세스/리프레시 토큰을 발급합니다.")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refresh(
            @Valid @RequestBody TokenRefreshRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request.getRefreshToken())));
    }

    @Operation(summary = "로그아웃", description = "현재 로그인한 사용자의 리프레시 토큰을 만료시킵니다.")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal Long userId) {
        authService.logout(userId);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}