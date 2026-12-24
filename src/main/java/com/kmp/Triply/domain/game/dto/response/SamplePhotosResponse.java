package com.kmp.Triply.domain.game.dto.response;

import com.kmp.Triply.domain.tourism.service.TourismApiService.SamplePhoto;

import java.util.List;

/**
 * 예시 사진 후보. 화면은 photos 를 보여주고, 고른 사진의 url 을 예시 사진 제출의 imageUrl 로 넘긴다.
 * title 은 관광공사 항목 이름("공산성 쌍수정")이라 사진 아래에 작게 적기 좋다. 비어 있을 수 있다.
 */
public record SamplePhotosResponse(Long missionId, List<Photo> photos) {

    public record Photo(String url, String title) {
    }

    public static SamplePhotosResponse of(Long missionId, List<SamplePhoto> photos) {
        return new SamplePhotosResponse(missionId, photos.stream()
                .map(photo -> new Photo(photo.url(), photo.title()))
                .toList());
    }
}
