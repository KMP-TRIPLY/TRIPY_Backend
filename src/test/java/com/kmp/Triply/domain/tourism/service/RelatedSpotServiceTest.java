package com.kmp.Triply.domain.tourism.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.Triply.domain.tourism.dto.response.RelatedSpotsResponse.Place;
import com.kmp.Triply.domain.tourism.service.RelatedSpotService.RelatedItem;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 코스를 끝낸 뒤 "다음에 가 볼 곳". 관광공사 연관 관광지 응답을 읽어 분류별로 고른다.
 */
class RelatedSpotServiceTest {

    private final RelatedSpotService service =
            new RelatedSpotService(null, null, new ObjectMapper(), "key", "http://x", "202504", 1);

    // 2026-12-16 운영 서버에서 받은 실제 응답(공주 갑사)을 줄인 것
    private static final String SAMPLE = """
            {"response": {"header":{"resultCode":"0000","resultMsg":"OK"},"body": {"items": {"item":[
            {"baseYm":"202504","tAtsNm":"갑사","signguNm":"공주시","rlteTatsNm":"동학사","rlteSignguNm":"공주시",
             "rlteCtgryLclsNm":"관광지","rlteCtgryMclsNm":"역사관광","rlteCtgrySclsNm":"종교성지","rlteRank":"1"},
            {"baseYm":"202504","tAtsNm":"갑사","signguNm":"공주시","rlteTatsNm":"금강사","rlteSignguNm":"공주시",
             "rlteCtgryLclsNm":"관광지","rlteCtgryMclsNm":"역사관광","rlteCtgrySclsNm":"종교성지","rlteRank":"2"}
            ]},"numOfRows":2,"pageNo":1,"totalCount":815}}}
            """;

    @Test
    void 관광공사_응답을_읽는다() throws Exception {
        List<RelatedItem> items = service.parse(SAMPLE);

        assertThat(items).hasSize(2);
        assertThat(items.get(0)).isEqualTo(new RelatedItem("갑사", "동학사", "관광지", "역사관광", "종교성지", "공주시", 1));
    }

    @Test
    void 항목이_하나면_배열이_아니라_객체로_와도_읽는다() throws Exception {
        String one = """
                {"response":{"body":{"items":{"item":{"tAtsNm":"공산성","rlteTatsNm":"곰골식당",
                "rlteCtgryLclsNm":"음식","rlteCtgryMclsNm":"음식","rlteCtgrySclsNm":"한식","rlteRank":"6"}}}}}
                """;
        assertThat(service.parse(one)).extracting(RelatedItem::name).containsExactly("곰골식당");
        assertThat(service.parse("{\"response\":{\"body\":{\"items\":\"\"}}}")).isEmpty();
    }

    @Test
    void 기준_관광지가_스팟과_같은_것만_쓴다() {
        List<RelatedItem> items = List.of(
                item("공산성", "무령왕릉", "관광지", 1),
                item("공산성길", "엉뚱한곳", "관광지", 1),
                item("공산성", "곰골식당", "음식", 6));

        assertThat(RelatedSpotService.filterToBasis(items, "공산성"))
                .extracting(RelatedItem::name).containsExactly("무령왕릉", "곰골식당");
        // 띄어쓰기만 다른 이름은 같은 곳으로 본다
        assertThat(RelatedSpotService.filterToBasis(List.of(item("공주무령왕릉과왕릉원", "공산성", "관광지", 1)), "공주 무령왕릉과 왕릉원"))
                .hasSize(1);
    }

    @Test
    void 분류별로_순위순_5곳_코스에_있는_곳과_중복은_뺀다() {
        List<RelatedItem> items = List.of(
                item("공산성", "무령왕릉", "관광지", 1),          // 코스에 이미 있음 → 제외
                item("공산성", "국립공주박물관", "관광지", 2),
                item("마곡사", "국립공주박물관", "관광지", 9),    // 같은 곳, 순위 나쁨 → 제외
                item("공산성", "마곡사", "관광지", 3),            // 코스에 이미 있음 → 제외
                item("공산성", "공주산성시장", "관광지", 4),
                item("공산성", "곰골식당", "음식", 6),
                item("마곡사", "갑사", "관광지", 5),
                item("마곡사", "동학사", "관광지", 7),
                item("마곡사", "신원사", "관광지", 8),
                item("마곡사", "계룡산", "관광지", 10),
                item("마곡사", "여섯번째", "관광지", 11));

        List<Place> picked = RelatedSpotService.pick(items, "관광지",
                Set.of(RelatedSpotService.normalize("무령왕릉"), RelatedSpotService.normalize("마곡사")));

        assertThat(picked).extracting(Place::getName)
                .containsExactly("국립공주박물관", "공주산성시장", "갑사", "동학사", "신원사");
        assertThat(picked.get(0).getFromSpot()).isEqualTo("공산성");
        assertThat(picked.get(0).getCategory()).isEqualTo("역사관광 · 종교성지");
        assertThat(RelatedSpotService.pick(items, "음식", Set.of())).extracting(Place::getName).containsExactly("곰골식당");
        assertThat(RelatedSpotService.pick(items, "숙박", Set.of())).isEmpty();
    }

    @Test
    void 이름이_조금_달라도_코스에_있는_곳은_뺀다() {
        Set<String> course = Set.of(RelatedSpotService.normalize("공주 무령왕릉과 왕릉원"), RelatedSpotService.normalize("공산성"));

        assertThat(RelatedSpotService.isCourseSpot(RelatedSpotService.normalize("무령왕릉"), course)).isTrue();
        assertThat(RelatedSpotService.isCourseSpot(RelatedSpotService.normalize("공산성"), course)).isTrue();
        assertThat(RelatedSpotService.isCourseSpot(RelatedSpotService.normalize("국립공주박물관"), course)).isFalse();
        // 두 글자는 우연히 겹치기 쉬워 정확히 같을 때만 뺀다
        assertThat(RelatedSpotService.isCourseSpot(RelatedSpotService.normalize("공주"), course)).isFalse();
    }

    @Test
    void 주소로_시군구_코드를_찾는다() {
        assertThat(RelatedSpotService.sigunguCode("충청남도 공주시 웅진로 280")).isEqualTo("44150");
        assertThat(RelatedSpotService.sigunguCode("충청남도 부여군 부여읍 금성로 5")).isEqualTo("44760");
        assertThat(RelatedSpotService.sigunguCode("충청남도 천안시 동남구 목천읍")).isEqualTo("44131");
        assertThat(RelatedSpotService.sigunguCode("서울특별시 중구")).isNull();
        assertThat(RelatedSpotService.sigunguCode(null)).isNull();
    }

    private static RelatedItem item(String basis, String name, String large, int rank) {
        return new RelatedItem(basis, name, large, "역사관광", "종교성지", "공주시", rank);
    }
}
