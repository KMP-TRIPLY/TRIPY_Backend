package com.kmp.Triply.domain.ranking.service;

import com.kmp.Triply.domain.user.entity.Role;
import com.kmp.Triply.domain.user.entity.User;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RankingHostRolesTest {

    @Test
    void 체험_계정은_체험_방끼리의_순위를_본다() {
        User judge = User.demo("abc123", "심사위원 1234");

        assertThat(RankingService.rankedHostRoles(judge)).containsExactly(Role.DEMO);
    }

    @Test
    void 일반_사용자와_비로그인은_체험_방을_보지_않는다() {
        User normal = User.builder().nickname("여행자").build();

        assertThat(RankingService.rankedHostRoles(normal)).doesNotContain(Role.DEMO).contains(Role.USER);
        assertThat(RankingService.rankedHostRoles(null)).doesNotContain(Role.DEMO).contains(Role.USER);
    }
}
