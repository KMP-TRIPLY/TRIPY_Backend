package com.kmp.Triply.domain.game.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.Triply.domain.course.entity.CourseSpot;
import com.kmp.Triply.domain.game.dto.request.SpotArriveRequest;
import com.kmp.Triply.domain.user.entity.SocialProvider;
import com.kmp.Triply.domain.user.entity.User;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 스팟 도착 인증. 현장 방문 인증이 서비스의 핵심이라 일반 사용자는 GPS 를 건너뛸 수 없다.
 * 건너뛰기는 충청에 갈 수 없는 심사위원용 체험 계정과 관리자에게만 열려 있다.
 */
class SpotArriveGpsTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final GamePlayService service =
            new GamePlayService(null, null, null, null, null, null, null, MAPPER, null, null, null);

    // 단양 도담삼봉 근처, 반경 200m
    private final CourseSpot spot = CourseSpot.builder()
            .lat(new BigDecimal("36.9967"))
            .lng(new BigDecimal("128.3446"))
            .radiusMeters(200)
            .build();

    @Test
    void 일반_사용자는_GPS를_건너뛸_수_없다() throws Exception {
        assertThatThrownBy(() -> service.verifyArrival(normalUser(), spot, request(null, null, true)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.GPS_REQUIRED);
    }

    @Test
    void 일반_사용자가_좌표_없이_도착하면_거부한다() throws Exception {
        assertThatThrownBy(() -> service.verifyArrival(normalUser(), spot, request(null, null, false)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.INVALID_INPUT_VALUE);
    }

    @Test
    void 반경_안이면_거리를_돌려주고_밖이면_거부한다() throws Exception {
        Integer distance = service.verifyArrival(normalUser(), spot, request("36.9970", "128.3446", false));
        assertThat(distance).isBetween(0, 200);

        // 약 1.1km 북쪽
        assertThatThrownBy(() -> service.verifyArrival(normalUser(), spot, request("37.0067", "128.3446", false)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.OUT_OF_RANGE);
    }

    @Test
    void 체험_계정은_GPS_없이_도착할_수_있다() throws Exception {
        User demo = User.demo("abc123", "심사위원 1234");

        assertThat(demo.isDemo()).isTrue();
        assertThat(service.verifyArrival(demo, spot, request(null, null, true))).isNull();
    }

    @Test
    void 체험_계정도_좌표를_보내면_일반_사용자처럼_검사한다() throws Exception {
        User demo = User.demo("abc123", "심사위원 1234");

        assertThatThrownBy(() -> service.verifyArrival(demo, spot, request("37.0067", "128.3446", false)))
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(ErrorCode.OUT_OF_RANGE);
    }

    @Test
    void 관리자는_QA를_위해_GPS를_건너뛸_수_있다() throws Exception {
        User admin = normalUser();
        ReflectionTestUtils.setField(admin, "role", com.kmp.Triply.domain.user.entity.Role.ADMIN);

        assertThat(service.verifyArrival(admin, spot, request(null, null, true))).isNull();
    }

    private static User normalUser() {
        return User.builder()
                .email("a@b.c")
                .nickname("여행자")
                .socialProvider(SocialProvider.KAKAO)
                .socialId("kakao_1")
                .build();
    }

    private static SpotArriveRequest request(String lat, String lng, boolean skipGps) throws Exception {
        return MAPPER.readValue("""
                {"lat":%s,"lng":%s,"skipGps":%s}
                """.formatted(lat, lng, skipGps), SpotArriveRequest.class);
    }
}
