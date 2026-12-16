package com.kmp.Triply.domain.tourism.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * 코스를 끝낸 뒤 "다음에 가 볼 곳". 한국관광공사 관광지별 연관 관광지 정보(티맵 내비게이션 이동 기준).
 */
@Getter
@Builder
public class RelatedSpotsResponse {

    private Long courseId;
    /** 데이터 기준 월 (yyyyMM). 원천 데이터가 월 단위라 화면에 "2025년 4월 기준"처럼 적는다 */
    private String baseYm;
    private String source;
    private List<Place> attractions;
    private List<Place> foods;
    private List<Place> stays;

    @Getter
    @Builder
    public static class Place {
        private String name;
        /** 세부 분류 (예: 역사관광 · 종교성지, 한식, 호텔) */
        private String category;
        /** 시군구 (예: 공주시) */
        private String region;
        /** 연관 순위. 작을수록 기준 관광지에서 이 곳으로 많이 이동했다 */
        private int rank;
        /** 어느 코스 스팟에서 많이 이동했는지 (예: 공산성) */
        private String fromSpot;
    }
}
