package com.kmp.Triply.domain.game.service;

import com.kmp.Triply.domain.course.entity.CourseSpot;
import com.kmp.Triply.domain.tourism.entity.TourismSpot;
import com.kmp.Triply.domain.user.entity.SocialProvider;
import com.kmp.Triply.domain.user.entity.User;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 체험 계정의 "예시 사진으로 제출". 심사위원은 현장에 갈 수 없어서, 그 스팟의 관광공사 대표 사진으로
 * 사진 미션의 AI 판정까지 체험한다. 일반 사용자는 쓸 수 없고, 서버는 관광공사 이미지 서버에만 요청한다.
 */
class SamplePhotoTest {

    private static final String KTO_PHOTO = "http://tong.visitkorea.or.kr/cms/resource/12/1234512_image2_1.jpg";

    private final User normal = User.builder()
            .email("a@b.c").nickname("여행자")
            .socialProvider(SocialProvider.KAKAO).socialId("kakao_1")
            .build();
    private final User demo = User.demo("abc123", "심사위원 1234");

    @Test
    void 체험_계정은_스팟의_관광공사_대표_사진을_쓴다() {
        GamePlayService.SampleSource source = GamePlayService.sampleSourceFor(demo, spotWithPhoto(KTO_PHOTO));
        assertThat(source.hasUrl()).isTrue();
        assertThat(source.thumbnailUrl()).isEqualTo(KTO_PHOTO);
    }

    @Test
    void 대표_사진이_비어_있으면_관광공사에서_찾을_콘텐츠_ID를_준다() {
        // 코스 스팟은 손으로 넣은 것이 많아 대표 사진이 비어 있다
        CourseSpot spot = CourseSpot.builder()
                .tourismSpot(TourismSpot.builder().openApiContentId("MANUAL-BUYEO-MUSEUM").thumbnailUrl(null).build())
                .build();
        GamePlayService.SampleSource source = GamePlayService.sampleSourceFor(demo, spot);
        assertThat(source.hasUrl()).isFalse();
        assertThat(source.openApiContentId()).isEqualTo("MANUAL-BUYEO-MUSEUM");
        assertThat(GamePlayService.sampleSourceFor(demo, spotWithPhoto(" ")).hasUrl()).isFalse();
    }

    @Test
    void 일반_계정은_예시_사진을_쓸_수_없다() {
        assertError(() -> GamePlayService.sampleSourceFor(normal, spotWithPhoto(KTO_PHOTO)), ErrorCode.SAMPLE_PHOTO_DEMO_ONLY);
    }

    @Test
    void 관광지_정보가_없는_스팟이면_404() {
        assertError(() -> GamePlayService.sampleSourceFor(demo, CourseSpot.builder().build()), ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
    }

    @Test
    void 체험_계정만_AI_불통과여도_진행한다() {
        PhotoVerdict failed = new PhotoVerdict(false, 0.1, "박물관 외관", "사람을 찍으라는 미션인데 사람이 없다");
        PhotoVerdict passed = new PhotoVerdict(true, 0.9, "사람 두 명", "사람이 보인다");

        assertThat(GamePlayService.demoPassThrough(demo, failed)).isTrue();
        assertThat(GamePlayService.demoPassThrough(demo, passed)).isFalse();   // 통과면 그냥 통과
        assertThat(GamePlayService.demoPassThrough(normal, failed)).isFalse(); // 일반 사용자는 그대로 오답
    }

    @Test
    void 관광공사_이미지_서버만_받아온다() {
        assertThat(SamplePhotoFetcher.allowedUri(KTO_PHOTO).getHost()).isEqualTo("tong.visitkorea.or.kr");
        assertThat(SamplePhotoFetcher.allowedUri("https://cdn.visitkorea.or.kr/img/a.jpg")).isNotNull();

        // 내부 주소, 다른 사이트, 비슷한 이름, 다른 포트, 다른 프로토콜은 거절
        for (String url : new String[]{
                "http://169.254.169.254/latest/meta-data",
                "http://localhost:8080/actuator",
                "https://example.com/a.jpg",
                "https://visitkorea.or.kr.evil.com/a.jpg",
                "https://evilvisitkorea.or.kr/a.jpg",
                "http://tong.visitkorea.or.kr:8080/a.jpg",
                "http://user@tong.visitkorea.or.kr/a.jpg",
                "file:///etc/passwd",
                "",
                "not a url"}) {
            assertError(() -> SamplePhotoFetcher.allowedUri(url), ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
        }
        assertError(() -> SamplePhotoFetcher.allowedUri(null), ErrorCode.SAMPLE_PHOTO_UNAVAILABLE);
    }

    @Test
    void 받아온_사진도_업로드와_같은_기준으로_확인한다() {
        MissionPhotoReader reader = new MissionPhotoReader(10);
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};

        assertThat(reader.readBytes(jpeg).contentType()).isEqualTo("image/jpeg");
        assertError(() -> reader.readBytes(new byte[]{'<', 'h', 't', 'm', 'l', '>'}), ErrorCode.INVALID_PHOTO);
        assertError(() -> reader.readBytes(new byte[11]), ErrorCode.INVALID_PHOTO);
        assertError(() -> reader.readBytes(new byte[0]), ErrorCode.INVALID_PHOTO);
    }

    private static CourseSpot spotWithPhoto(String url) {
        return CourseSpot.builder().tourismSpot(TourismSpot.builder().thumbnailUrl(url).build()).build();
    }

    private static void assertError(org.assertj.core.api.ThrowableAssert.ThrowingCallable call, ErrorCode code) {
        assertThatThrownBy(call)
                .isInstanceOf(CustomException.class)
                .extracting(e -> ((CustomException) e).getErrorCode())
                .isEqualTo(code);
    }
}
