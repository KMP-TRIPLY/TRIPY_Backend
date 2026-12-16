package com.kmp.Triply.domain.tourism.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** 관광사진 정보에서 스팟 사진을 고를 때, 키워드만 맞는 엉뚱한 사진을 붙이지 않는다. */
class GalleryPhotoPickTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void 제목이_스팟_이름으로_시작하는_사진만_쓴다() throws Exception {
        List<JsonNode> items = items("""
                [{"galTitle":"공주 공산성길 카페거리","galWebImageUrl":"http://tong.visitkorea.or.kr/a.jpg"},
                 {"galTitle":"공산성 금서루","galWebImageUrl":"http://tong.visitkorea.or.kr/b.jpg"},
                 {"galTitle":"공산성","galWebImageUrl":"http://tong.visitkorea.or.kr/c.jpg"}]
                """);

        assertThat(TourismApiService.pickGalleryPhoto(items, "공산성")).isEqualTo("http://tong.visitkorea.or.kr/b.jpg");
    }

    @Test
    void 맞는_사진이_없거나_주소가_비면_null() throws Exception {
        assertThat(TourismApiService.pickGalleryPhoto(items("""
                [{"galTitle":"부여 궁남지","galWebImageUrl":""},
                 {"galTitle":"공주 한옥마을","galWebImageUrl":"http://tong.visitkorea.or.kr/d.jpg"}]
                """), "궁남지")).isNull();
        assertThat(TourismApiService.pickGalleryPhoto(List.of(), "궁남지")).isNull();
        assertThat(TourismApiService.pickGalleryPhoto(List.of(), " ")).isNull();
    }

    private static List<JsonNode> items(String json) throws Exception {
        List<JsonNode> list = new ArrayList<>();
        MAPPER.readTree(json).forEach(list::add);
        return list;
    }
}
