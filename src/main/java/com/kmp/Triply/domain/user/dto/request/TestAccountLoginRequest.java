package com.kmp.Triply.domain.user.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공모전 심사용 테스트 계정 로그인 (아이디·비밀번호) */
@Getter
@NoArgsConstructor
public class TestAccountLoginRequest {

    @NotBlank(message = "아이디를 입력해 주세요.")
    private String loginId;

    @NotBlank(message = "비밀번호를 입력해 주세요.")
    private String password;

    public TestAccountLoginRequest(String loginId, String password) {
        this.loginId = loginId;
        this.password = password;
    }
}
