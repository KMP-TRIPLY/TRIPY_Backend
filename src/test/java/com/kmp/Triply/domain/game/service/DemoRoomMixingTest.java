package com.kmp.Triply.domain.game.service;

import com.kmp.Triply.domain.game.entity.GameRoom;
import com.kmp.Triply.domain.user.entity.Role;
import com.kmp.Triply.domain.user.entity.SocialProvider;
import com.kmp.Triply.domain.user.entity.User;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 체험 계정은 GPS 없이 도착할 수 있으므로 일반 사용자의 방에 섞이면 팀 전체가 현장 인증 없이 진행된다.
 * 체험 계정끼리, 일반 계정끼리만 같은 방에 들어간다.
 */
class DemoRoomMixingTest {

    private final User normal = User.builder()
            .email("a@b.c").nickname("여행자")
            .socialProvider(SocialProvider.KAKAO).socialId("kakao_1")
            .build();
    private final User demo = User.demo("abc123", "심사위원 1234");

    @Test
    void 체험_계정은_일반_방에_못_들어간다() {
        assertThatThrownBy(() -> GameRoomService.validateSameAccountKind(roomHostedBy(normal), demo))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEMO_ROOM_MIXING);
    }

    @Test
    void 일반_계정은_체험_방에_못_들어간다() {
        assertThatThrownBy(() -> GameRoomService.validateSameAccountKind(roomHostedBy(demo), normal))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.DEMO_ROOM_MIXING);
    }

    @Test
    void 같은_종류끼리는_들어간다() {
        assertThatCode(() -> GameRoomService.validateSameAccountKind(roomHostedBy(normal), normal))
                .doesNotThrowAnyException();
        assertThatCode(() -> GameRoomService.validateSameAccountKind(roomHostedBy(demo), demo))
                .doesNotThrowAnyException();
    }

    @Test
    void 방_목록에는_들어갈_수_있는_방만_보인다() {
        // 목록에 보이는 방(방장 역할)과 실제로 들어갈 수 있는 방이 같은 기준이어야 한다.
        for (User viewer : new User[]{normal, demo}) {
            for (User host : new User[]{normal, demo}) {
                boolean visible = GameRoomService.visibleHostRoles(viewer).contains(host.getRole());
                boolean joinable = host.isDemo() == viewer.isDemo();
                assertThat(visible).as("viewer=%s host=%s", viewer.getRole(), host.getRole()).isEqualTo(joinable);
            }
        }
        assertThat(GameRoomService.visibleHostRoles(normal)).contains(Role.USER, Role.ADMIN);
    }

    private static GameRoom roomHostedBy(User host) {
        GameRoom room = mock(GameRoom.class);
        when(room.getHost()).thenReturn(host);
        return room;
    }
}
