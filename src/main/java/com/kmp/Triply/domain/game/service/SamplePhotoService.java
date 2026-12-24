package com.kmp.Triply.domain.game.service;

import com.kmp.Triply.domain.game.dto.response.MissionSubmitResponse;
import com.kmp.Triply.domain.game.dto.response.SamplePhotosResponse;
import com.kmp.Triply.domain.tourism.service.TourismApiService;
import com.kmp.Triply.domain.tourism.service.TourismApiService.SamplePhoto;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 체험 계정의 "예시 사진으로 제출".
 *
 * <p>순서: 일반 제출과 같은 검사 → 스팟의 관광공사 대표 사진 주소 확보(없으면 이름·좌표로 찾아 저장)
 * → 사진 받아오기 → 업로드와 같은 형식 검사 → 일반 사진 제출과 똑같이 AI 판정·저장·채점.
 *
 * <p>트랜잭션을 걸지 않는다. 외부(관광공사·이미지 서버) 호출 동안 DB 커넥션을 붙잡지 않기 위해서다.
 * 각 단계가 자기 트랜잭션을 가진다.
 */
@Service
@RequiredArgsConstructor
public class SamplePhotoService {

    private final GamePlayService gamePlayService;
    private final TourismApiService tourismApiService;
    private final SamplePhotoFetcher samplePhotoFetcher;
    private final MissionPhotoReader missionPhotoReader;

    /** 이 미션에 낼 수 있는 예시 사진 후보. 화면은 이 목록을 보여주고 하나를 골라 submit 에 넘긴다. */
    public SamplePhotosResponse candidates(Long userId, Long missionId, Long roomId) {
        GamePlayService.SampleSource source = gamePlayService.samplePhotoSource(userId, missionId, roomId);
        return SamplePhotosResponse.of(missionId, photosFor(source));
    }

    public MissionSubmitResponse submit(Long userId, Long missionId, Long roomId) {
        return submit(userId, missionId, roomId, null);
    }

    /**
     * imageUrl 이 없으면 후보의 첫 장으로 낸다 (사진 고르기 화면이 없는 이전 화면과 호환).
     * 있으면 후보 목록에 든 주소만 받는다 — 아무 주소나 서버가 받아오게 두지 않는다.
     */
    public MissionSubmitResponse submit(Long userId, Long missionId, Long roomId, String imageUrl) {
        GamePlayService.SampleSource source = gamePlayService.samplePhotoSource(userId, missionId, roomId);
        List<SamplePhoto> photos = photosFor(source);
        String url = StringUtils.hasText(imageUrl)
                ? photos.stream().map(SamplePhoto::url).filter(imageUrl::equals).findFirst()
                        .orElseThrow(() -> new CustomException(ErrorCode.SAMPLE_PHOTO_NOT_ALLOWED))
                : photos.get(0).url();
        MissionPhotoReader.Image image = missionPhotoReader.readBytes(samplePhotoFetcher.fetch(url));
        return gamePlayService.submitPhotoMission(userId, missionId, roomId, image.bytes(), image.contentType(), true);
    }

    /** 관광공사에서 모은 후보. 하나도 못 모으면 지금까지처럼 대표 사진 한 장(없으면 찾아서)으로 돌아간다. */
    private List<SamplePhoto> photosFor(GamePlayService.SampleSource source) {
        List<SamplePhoto> photos = tourismApiService.findSamplePhotos(source.openApiContentId());
        if (!photos.isEmpty()) {
            return photos;
        }
        String url = source.hasUrl()
                ? source.thumbnailUrl()
                : tourismApiService.findThumbnailUrl(source.openApiContentId())
                        .or(() -> tourismApiService.findGalleryPhoto(source.openApiContentId()))
                        .orElseThrow(() -> new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE));
        return List.of(new SamplePhoto(url, null));
    }
}
