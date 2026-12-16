package com.kmp.Triply.domain.tourism.service;

import com.kmp.Triply.domain.course.repository.CourseSpotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 서버가 켜지면, 코스 스팟 중 대표 사진이 비어 있는 곳을 관광공사 API 에서 한 번 채운다.
 *
 * <p>코스 스팟은 손으로 넣은 것이 많아(MANUAL-...) 대표 사진이 비어 있다. 그대로 두면 앱의 코스 화면에
 * 사진이 없고, 체험 계정의 "예시 사진으로 제출"도 첫 요청 때 관광공사를 기다려야 한다.
 * 찾은 사진은 tourism_spots.thumbnail_url 에 저장되므로 다음 시작부터는 이미 채운 곳을 다시 부르지 않는다.
 * 관광공사에도 사진이 없는 곳은 시작할 때마다 다시 찾아보지만, 일일 호출 한도를 생각해 한 번에
 * {@code triply.thumbnail-warmup.max-per-start} 곳까지만 본다.
 *
 * <p>서버 시작을 늦추지 않게 별도 스레드에서 돈다. 실패해도 서버 동작에는 영향이 없다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CourseSpotThumbnailWarmer {

    private final CourseSpotRepository courseSpotRepository;
    private final TourismApiService tourismApiService;

    @Value("${triply.thumbnail-warmup.enabled:true}")
    private boolean enabled;

    @Value("${triply.thumbnail-warmup.max-per-start:60}")
    private int maxPerStart;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        if (!enabled) {
            return;
        }
        Thread worker = new Thread(this::warmUp, "course-thumbnail-warmup");
        worker.setDaemon(true);
        worker.start();
    }

    /** 채운 개수를 돌려준다 (테스트용) */
    int warmUp() {
        List<String> missing;
        try {
            missing = courseSpotRepository.findContentIdsWithoutThumbnail();
        } catch (Exception e) {
            log.warn("[thumbnail-warmup] 대상 조회 실패: {}", e.getMessage());
            return 0;
        }
        if (missing.isEmpty()) {
            return 0;
        }
        int filled = 0;
        int tried = 0;
        for (String contentId : missing) {
            if (tried >= maxPerStart) {
                break;
            }
            tried++;
            // 국문 관광정보에서 먼저 찾고, 없으면 관광사진 정보에서 찾는다
            if (tourismApiService.findThumbnailUrl(contentId).isPresent()
                    || tourismApiService.findGalleryPhoto(contentId).isPresent()) {
                filled++;
            }
        }
        log.info("[thumbnail-warmup] 코스 스팟 대표 사진 {}곳 중 {}곳 채움 (비어 있던 곳 {}곳)", tried, filled, missing.size());
        return filled;
    }
}
