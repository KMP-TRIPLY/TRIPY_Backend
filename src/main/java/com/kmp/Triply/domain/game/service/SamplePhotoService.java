package com.kmp.Triply.domain.game.service;

import com.kmp.Triply.domain.game.dto.response.MissionSubmitResponse;
import com.kmp.Triply.domain.tourism.service.TourismApiService;
import com.kmp.Triply.global.exception.CustomException;
import com.kmp.Triply.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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

    public MissionSubmitResponse submit(Long userId, Long missionId, Long roomId) {
        GamePlayService.SampleSource source = gamePlayService.samplePhotoSource(userId, missionId, roomId);
        String url = source.hasUrl()
                ? source.thumbnailUrl()
                : tourismApiService.findThumbnailUrl(source.openApiContentId())
                        .or(() -> tourismApiService.findGalleryPhoto(source.openApiContentId()))
                        .orElseThrow(() -> new CustomException(ErrorCode.SAMPLE_PHOTO_UNAVAILABLE));
        MissionPhotoReader.Image image = missionPhotoReader.readBytes(samplePhotoFetcher.fetch(url));
        return gamePlayService.submitPhotoMission(userId, missionId, roomId, image.bytes(), image.contentType(), true);
    }
}
