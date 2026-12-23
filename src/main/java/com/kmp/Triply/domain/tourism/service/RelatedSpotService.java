package com.kmp.Triply.domain.tourism.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.Triply.domain.course.repository.CourseSpotRepository;
import com.kmp.Triply.domain.course.repository.CourseSpotRepository.CoursePlace;
import com.kmp.Triply.domain.tourism.dto.response.RelatedSpotsResponse;
import com.kmp.Triply.domain.tourism.dto.response.RelatedSpotsResponse.Place;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 코스를 끝낸 뒤 "다음에 가 볼 곳"을 한국관광공사 관광지별 연관 관광지 정보(TarRlteTarService1)로 찾는다.
 *
 * <p>트리플리가 풀려는 문제는 "충청 관광은 사진 찍고 바로 떠나 체류 시간이 짧다"는 것이다. 게임이 끝난
 * 순간에 실제로 사람들이 그 다음에 많이 간 관광지·식당·숙소를 보여주면, 그 지역에 더 머물 이유가 생긴다.
 *
 * <p>데이터는 티맵 내비게이션 이동(차량) 기준이고 월 단위다. 원천 데이터가 2025년 4월까지라
 * 기준 월은 설정값({@code tourism.related.base-ym})으로 둔다. 스팟 이름별로 다른 관광공사 호출과 같은
 * 시간({@code tourism.api.cache-hours}) 동안 메모리에 담아 둔다 (일일 호출 한도와 실제 호출 이력의 균형).
 */
@Slf4j
@Service
public class RelatedSpotService {

    static final String SOURCE = "한국관광공사 관광지별 연관 관광지 정보 (티맵 내비게이션 이동 기준)";
    private static final int PER_CATEGORY = 5;

    private final CourseSpotRepository courseSpotRepository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String baseUrl;
    private final String baseYm;
    private final Duration cacheTtl;

    private final Map<String, CachedItems> cache = new ConcurrentHashMap<>();

    private record CachedItems(List<RelatedItem> items, Instant expiresAt) {}

    /** 관광공사 응답 한 줄 */
    record RelatedItem(String basis, String name, String large, String middle, String small,
                       String region, int rank) {}

    public RelatedSpotService(CourseSpotRepository courseSpotRepository,
                              RestClient restClient,
                              ObjectMapper objectMapper,
                              @Value("${tourism.api.key}") String apiKey,
                              @Value("${tourism.related.base-url:https://apis.data.go.kr/B551011/TarRlteTarService1}") String baseUrl,
                              @Value("${tourism.related.base-ym:202504}") String baseYm,
                              @Value("${tourism.api.cache-hours:1}") int cacheHours) {
        this.courseSpotRepository = courseSpotRepository;
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.baseYm = baseYm;
        this.cacheTtl = Duration.ofHours(Math.max(cacheHours, 1));
    }

    public RelatedSpotsResponse forCourse(Long courseId) {
        List<CoursePlace> places = courseSpotRepository.findPlacesOfCourse(courseId);
        if (places.isEmpty()) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }
        List<RelatedItem> all = new ArrayList<>();
        for (CoursePlace place : places) {
            all.addAll(relatedOf(place));
        }
        Set<String> courseSpotNames = places.stream().map(p -> normalize(p.getName())).collect(Collectors.toSet());
        return RelatedSpotsResponse.builder()
                .courseId(courseId)
                .baseYm(baseYm)
                .source(SOURCE)
                .attractions(pick(all, "관광지", courseSpotNames))
                .foods(pick(all, "음식", courseSpotNames))
                .stays(pick(all, "숙박", courseSpotNames))
                .build();
    }

    /**
     * 한 분류에서 상위 몇 곳. 이미 코스에 있는 곳은 빼고, 여러 스팟에서 같은 곳이 나오면 순위가 가장 좋은 쪽을 남긴다.
     */
    static List<Place> pick(List<RelatedItem> items, String large, Set<String> excludeNormalized) {
        Map<String, RelatedItem> best = new LinkedHashMap<>();
        items.stream()
                .filter(i -> large.equals(i.large()))
                .filter(i -> !isCourseSpot(normalize(i.name()), excludeNormalized))
                .sorted(Comparator.comparingInt(RelatedItem::rank))
                .forEach(i -> best.putIfAbsent(normalize(i.name()), i));
        return best.values().stream()
                .limit(PER_CATEGORY)
                .map(i -> Place.builder()
                        .name(i.name())
                        .category(joinCategory(i.middle(), i.small()))
                        .region(i.region())
                        .rank(i.rank())
                        .fromSpot(i.basis())
                        .build())
                .toList();
    }

    private List<RelatedItem> relatedOf(CoursePlace place) {
        String name = place.getName();
        if (name == null || name.isBlank()) {
            return List.of();
        }
        CachedItems cached = cache.get(name);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return cached.items();
        }
        List<RelatedItem> items;
        try {
            String signguCd = sigunguCode(place.getAddress());
            items = filterToBasis(parse(callKeywordSearch(name, place.getAreaCode(), signguCd)), name);
            if (items.isEmpty() && signguCd != null) {
                // 기준 관광지가 주소와 다른 시군구로 잡혀 있을 수 있다. 시도 단위로 한 번 더 본다
                items = filterToBasis(parse(callKeywordSearch(name, place.getAreaCode(), null)), name);
            }
        } catch (Exception e) {
            // 연관 관광지는 덤이다. 관광공사가 실패해도 게임 결과 화면은 떠야 하므로 빈 목록으로 넘긴다.
            log.warn("[related] 연관 관광지 조회 실패 spot={} reason={}", name, e.getMessage());
            return List.of();
        }
        cache.put(name, new CachedItems(items, Instant.now().plus(cacheTtl)));
        return items;
    }

    private String callKeywordSearch(String keyword, String areaCd, String signguCd) {
        // 서비스키는 이미 인코딩된 값으로 받으므로(기존 관광공사 호출과 같다) 키워드만 인코딩해 붙인다
        StringBuilder uri = new StringBuilder(baseUrl).append("/searchKeyword1")
                .append("?serviceKey=").append(apiKey)
                .append("&keyword=").append(URLEncoder.encode(keyword, StandardCharsets.UTF_8))
                .append("&baseYm=").append(baseYm)
                .append("&numOfRows=50&pageNo=1&MobileOS=ETC&MobileApp=Triply&_type=json");
        if (areaCd != null && !areaCd.isBlank()) {
            uri.append("&areaCd=").append(areaCd);
        }
        if (signguCd != null) {
            uri.append("&signguCd=").append(signguCd);
        }
        return restClient.get().uri(java.net.URI.create(uri.toString())).retrieve().body(String.class);
    }

    List<RelatedItem> parse(String rawJson) throws Exception {
        List<RelatedItem> result = new ArrayList<>();
        if (rawJson == null) {
            return result;
        }
        JsonNode items = objectMapper.readTree(rawJson).path("response").path("body").path("items").path("item");
        List<JsonNode> nodes = new ArrayList<>();
        if (items.isArray()) {
            items.forEach(nodes::add);
        } else if (items.isObject()) {
            nodes.add(items);
        }
        for (JsonNode n : nodes) {
            result.add(new RelatedItem(
                    n.path("tAtsNm").asText(""),
                    n.path("rlteTatsNm").asText(""),
                    n.path("rlteCtgryLclsNm").asText(""),
                    n.path("rlteCtgryMclsNm").asText(""),
                    n.path("rlteCtgrySclsNm").asText(""),
                    n.path("rlteSignguNm").asText(""),
                    n.path("rlteRank").asInt(Integer.MAX_VALUE)));
        }
        return result;
    }

    /**
     * 키워드 검색은 이름이 비슷한 다른 기준 관광지도 섞어 줄 수 있다. 기준 관광지 이름이 스팟과 같은 것만 남기고,
     * 같은 것이 없으면 스팟 이름으로 시작하는 기준 관광지를 쓴다 (예: "공주 무령왕릉과 왕릉원" → "공주무령왕릉과왕릉원").
     */
    static List<RelatedItem> filterToBasis(List<RelatedItem> items, String spotName) {
        String wanted = normalize(spotName);
        List<RelatedItem> exact = items.stream().filter(i -> normalize(i.basis()).equals(wanted)).toList();
        if (!exact.isEmpty()) {
            return exact;
        }
        return items.stream()
                .filter(i -> {
                    String basis = normalize(i.basis());
                    return !basis.isEmpty() && (basis.startsWith(wanted) || wanted.startsWith(basis));
                })
                .toList();
    }

    /**
     * 이미 코스에 있는 곳인지. 이름이 조금 달라도 같은 곳으로 본다
     * (연관 관광지 "무령왕릉" ↔ 코스 스팟 "공주 무령왕릉과 왕릉원"). 두 글자 이하는 우연히 겹치기 쉬워 정확히 같을 때만 본다.
     */
    static boolean isCourseSpot(String name, Set<String> courseSpots) {
        if (name.isEmpty()) {
            return false;
        }
        for (String spot : courseSpots) {
            if (spot.equals(name)) {
                return true;
            }
            if (name.length() >= 3 && spot.length() >= 3 && (spot.contains(name) || name.contains(spot))) {
                return true;
            }
        }
        return false;
    }

    static String normalize(String s) {
        return s == null ? "" : s.replaceAll("[\\s·()\\[\\]/]", "").toLowerCase();
    }

    private static String joinCategory(String middle, String small) {
        if (middle.isBlank()) return small;
        if (small.isBlank() || small.equals(middle)) return middle;
        return middle + " · " + small;
    }

    /**
     * 주소의 시군구로 관광공사 시군구 코드를 찾는다. 충청권만 둔다 (트리플리 코스 지역). 모르면 null —
     * 그때는 시도 코드와 이름으로만 찾는다.
     */
    static String sigunguCode(String address) {
        if (address == null) {
            return null;
        }
        for (Map.Entry<String, String> e : SIGUNGU_CODES.entrySet()) {
            if (address.contains(e.getKey())) {
                return e.getValue();
            }
        }
        return null;
    }

    // 긴 이름(구 단위)을 먼저 본다 — "천안시 동남구"가 "천안시"보다 앞에 있어야 한다
    private static final Map<String, String> SIGUNGU_CODES = new LinkedHashMap<>();
    static {
        SIGUNGU_CODES.put("천안시 동남구", "44131");
        SIGUNGU_CODES.put("천안시 서북구", "44133");
        SIGUNGU_CODES.put("공주시", "44150");
        SIGUNGU_CODES.put("보령시", "44180");
        SIGUNGU_CODES.put("아산시", "44200");
        SIGUNGU_CODES.put("서산시", "44210");
        SIGUNGU_CODES.put("논산시", "44230");
        SIGUNGU_CODES.put("계룡시", "44250");
        SIGUNGU_CODES.put("당진시", "44270");
        SIGUNGU_CODES.put("금산군", "44710");
        SIGUNGU_CODES.put("부여군", "44760");
        SIGUNGU_CODES.put("서천군", "44770");
        SIGUNGU_CODES.put("청양군", "44790");
        SIGUNGU_CODES.put("홍성군", "44800");
        SIGUNGU_CODES.put("예산군", "44810");
        SIGUNGU_CODES.put("태안군", "44825");
        SIGUNGU_CODES.put("청주시 상당구", "43111");
        SIGUNGU_CODES.put("청주시 서원구", "43112");
        SIGUNGU_CODES.put("청주시 흥덕구", "43113");
        SIGUNGU_CODES.put("청주시 청원구", "43114");
        SIGUNGU_CODES.put("충주시", "43130");
        SIGUNGU_CODES.put("제천시", "43150");
        SIGUNGU_CODES.put("보은군", "43720");
        SIGUNGU_CODES.put("옥천군", "43730");
        SIGUNGU_CODES.put("영동군", "43740");
        SIGUNGU_CODES.put("증평군", "43745");
        SIGUNGU_CODES.put("진천군", "43750");
        SIGUNGU_CODES.put("괴산군", "43760");
        SIGUNGU_CODES.put("음성군", "43770");
        SIGUNGU_CODES.put("단양군", "43800");
        SIGUNGU_CODES.put("세종특별자치시", "36110");
        SIGUNGU_CODES.put("대전광역시 동구", "30110");
        SIGUNGU_CODES.put("대전광역시 중구", "30140");
        SIGUNGU_CODES.put("대전광역시 서구", "30170");
        SIGUNGU_CODES.put("대전광역시 유성구", "30200");
        SIGUNGU_CODES.put("대전광역시 대덕구", "30230");
    }
}
