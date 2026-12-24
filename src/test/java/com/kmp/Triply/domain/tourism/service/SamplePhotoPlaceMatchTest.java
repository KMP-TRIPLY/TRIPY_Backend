package com.kmp.Triply.domain.tourism.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SamplePhotoPlaceMatchTest {

    @Test
    void 이름이_같거나_앞에_지역명만_붙은_항목은_그_장소_자체다() {
        assertThat(TourismApiService.isMainPlace("마곡사 [유네스코 세계유산]", "마곡사")).isTrue();
        assertThat(TourismApiService.isMainPlace("공주 공산성 [유네스코 세계유산]", "공산성")).isTrue();
        assertThat(TourismApiService.isMainPlace("공주 무령왕릉과 왕릉원[유네스코 세계유산]", "공주 무령왕릉과 왕릉원")).isTrue();
        assertThat(TourismApiService.isMainPlace("독립기념관", "독립기념관")).isTrue();
    }

    @Test
    void 이름_뒤에_말이_붙은_하위_명소나_다른_곳은_그_장소_자체가_아니다() {
        assertThat(TourismApiService.isMainPlace("마곡사 천연송림욕장", "마곡사")).isFalse();
        assertThat(TourismApiService.isMainPlace("공산성 쌍수정", "공산성")).isFalse();
        assertThat(TourismApiService.isMainPlace("공산성본가", "공산성")).isFalse();
        assertThat(TourismApiService.isMainPlace("독립기념관 캠핑장", "독립기념관")).isFalse();
        // 앞에 붙은 말이 길면 지역명이 아니라 다른 장소다
        assertThat(TourismApiService.isMainPlace("공주공산성게스트하우스", "공산성")).isFalse();
    }
}
