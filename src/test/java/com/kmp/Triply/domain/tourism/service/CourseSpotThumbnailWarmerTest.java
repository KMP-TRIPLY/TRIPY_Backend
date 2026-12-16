package com.kmp.Triply.domain.tourism.service;

import com.kmp.Triply.domain.course.repository.CourseSpotRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourseSpotThumbnailWarmerTest {

    private final CourseSpotRepository repository = mock(CourseSpotRepository.class);
    private final TourismApiService tourismApiService = mock(TourismApiService.class);

    private CourseSpotThumbnailWarmer warmer(int max) {
        CourseSpotThumbnailWarmer warmer = new CourseSpotThumbnailWarmer(repository, tourismApiService);
        ReflectionTestUtils.setField(warmer, "enabled", true);
        ReflectionTestUtils.setField(warmer, "maxPerStart", max);
        return warmer;
    }

    @Test
    void 비어_있는_코스_스팟_사진을_관광공사에서_찾아_채운다() {
        when(repository.findContentIdsWithoutThumbnail()).thenReturn(List.of("MANUAL-A", "MANUAL-B", "MANUAL-C"));
        when(tourismApiService.findThumbnailUrl("MANUAL-A")).thenReturn(Optional.of("http://tong.visitkorea.or.kr/a.jpg"));
        when(tourismApiService.findThumbnailUrl("MANUAL-B")).thenReturn(Optional.empty()); // 관광공사에도 없음
        when(tourismApiService.findThumbnailUrl("MANUAL-C")).thenReturn(Optional.of("http://tong.visitkorea.or.kr/c.jpg"));

        assertThat(warmer(60).warmUp()).isEqualTo(2);
    }

    @Test
    void 한_번에_정해진_개수까지만_부른다() {
        when(repository.findContentIdsWithoutThumbnail()).thenReturn(List.of("A", "B", "C", "D"));
        when(tourismApiService.findThumbnailUrl(anyString())).thenReturn(Optional.empty());

        warmer(2).warmUp();

        verify(tourismApiService, times(2)).findThumbnailUrl(anyString());
    }

    @Test
    void 비어_있는_곳이_없으면_관광공사를_부르지_않는다() {
        when(repository.findContentIdsWithoutThumbnail()).thenReturn(List.of());

        assertThat(warmer(60).warmUp()).isZero();
        verify(tourismApiService, never()).findThumbnailUrl(anyString());
    }
}
