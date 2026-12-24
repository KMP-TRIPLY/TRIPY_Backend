package com.kmp.Triply.domain.game.service;

import tools.jackson.databind.json.JsonMapper;
import com.kmp.Triply.domain.course.entity.CourseSpot;
import com.kmp.Triply.domain.course.entity.Mission;
import com.kmp.Triply.domain.course.entity.MissionType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 판정 응답을 읽어내지 못했을 때 통과시키지 않는지 본다 — 여기서 봐주면 아무 사진이나 다 통과한다.
 */
class PhotoVerificationServiceTest {

    private static final double THRESHOLD = 0.7;

    private final JsonMapper objectMapper = JsonMapper.builder().build();

    @Test
    void 확신이_임계값_이상인_통과만_통과시킨다() throws Exception {
        assertThat(parse("""
                {"observed":"공산성 성벽과 금강","passed":true,"confidence":0.9,"reason":"성벽이 보인다"}
                """).passed()).isTrue();

        // 모델이 통과라고 해도 확신이 낮으면 통과가 아니다
        assertThat(parse("""
                {"observed":"흐릿한 담벼락","passed":true,"confidence":0.4,"reason":"단서가 약하다"}
                """).passed()).isFalse();
    }

    @Test
    void 거부_판정은_그대로_거부한다() throws Exception {
        PhotoVerdict verdict = parse("""
                {"observed":"휴대폰 화면 스크린샷","passed":false,"confidence":0.95,"reason":"스크린샷이다"}
                """);
        assertThat(verdict.passed()).isFalse();
        assertThat(verdict.note()).contains("스크린샷");
    }

    @Test
    void 응답이_망가지면_통과가_아니라_예외다() {
        // JSON 이 아예 없음
        assertThatThrownBy(() -> parse("판정할 수 없습니다")).isInstanceOf(IllegalStateException.class);
        // 빈 본문 (토큰 한도에서 잘린 경우)
        assertThatThrownBy(() -> parse("")).isInstanceOf(IllegalStateException.class);
        // 필드가 빠짐 — 기본값으로 메꿔 통과시키면 안 된다
        assertThatThrownBy(() -> parse("{\"reason\":\"좋아 보인다\"}")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void note_는_컬럼_길이를_넘지_않는다() {
        PhotoVerdict verdict = new PhotoVerdict(false, 0.1, "가".repeat(600), "나".repeat(600));
        assertThat(verdict.note().length()).isLessThanOrEqualTo(500);
    }


    @Test
    void 예시_사진일_때만_공식_사진이라고_알려준다() {
        Mission mission = Mission.builder()
                .courseSpot(CourseSpot.builder().build())
                .missionType(MissionType.PHOTO).question("현판이 보이도록 찍기").build();

        // 예시 사진은 미션 문구 없이 장소만 본다 — 미션 문구를 주면 모델이 세부 대상이 없다며 떨어뜨린다.
        assertThat(PhotoVerificationService.question(mission, true))
                .contains("관광지:", "한국관광공사 사진", "찍은 사진으로 보이는지")
                .doesNotContain("현판이 보이도록 찍기");
        // 사용자가 올린 사진에는 인터넷 이미지 거부 규칙이 그대로 살아 있어야 한다.
        assertThat(PhotoVerificationService.question(mission, false))
                .contains("현판이 보이도록 찍기")
                .doesNotContain("공식 사진");
    }

    private PhotoVerdict parse(String raw) throws Exception {
        return PhotoVerificationService.parse(objectMapper, raw, THRESHOLD);
    }
}
