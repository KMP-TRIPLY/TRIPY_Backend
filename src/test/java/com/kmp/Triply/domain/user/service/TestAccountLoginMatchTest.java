package com.kmp.Triply.domain.user.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TestAccountLoginMatchTest {

    private static final String ID = "openapi";
    private static final String PW = "2026openapi!";

    @Test
    void 공모전_양식의_아이디와_비밀번호면_통과한다() {
        assertThat(DemoAuthService.matchesTestAccount("openapi", "2026openapi!", ID, PW)).isTrue();
        assertThat(DemoAuthService.matchesTestAccount(" OpenAPI ", "2026openapi!", ID, PW)).isTrue();
        assertThat(DemoAuthService.matchesTestAccount("openapi@triply.kr", "2026openapi!", ID, PW)).isTrue();
    }

    @Test
    void 아이디나_비밀번호가_다르면_막는다() {
        assertThat(DemoAuthService.matchesTestAccount("openapi", "2026openapi", ID, PW)).isFalse();
        assertThat(DemoAuthService.matchesTestAccount("openapi2", "2026openapi!", ID, PW)).isFalse();
        assertThat(DemoAuthService.matchesTestAccount("admin", "2026openapi!", ID, PW)).isFalse();
        assertThat(DemoAuthService.matchesTestAccount(null, null, ID, PW)).isFalse();
    }
}
