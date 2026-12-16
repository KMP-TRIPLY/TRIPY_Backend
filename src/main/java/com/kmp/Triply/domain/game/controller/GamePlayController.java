package com.kmp.Triply.domain.game.controller;

import com.kmp.Triply.domain.game.dto.request.HintRequest;
import com.kmp.Triply.domain.game.dto.request.MissionSubmitRequest;
import com.kmp.Triply.domain.game.dto.request.SpotArriveRequest;
import com.kmp.Triply.domain.game.dto.response.HintResponse;
import com.kmp.Triply.domain.game.dto.response.MissionSubmitResponse;
import com.kmp.Triply.domain.game.dto.response.PlayMissionResponse;
import com.kmp.Triply.domain.game.dto.response.SpotArriveResponse;
import com.kmp.Triply.domain.game.dto.response.RoomProgressResponse;
import com.kmp.Triply.domain.game.service.GamePlayService;
import com.kmp.Triply.domain.game.service.MissionPhotoReader;
import com.kmp.Triply.domain.game.service.SamplePhotoFetcher;
import com.kmp.Triply.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "Game Play", description = "미션 대결 진행 API (도착·미션 조회·힌트·제출)")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class GamePlayController {

    private final GamePlayService gamePlayService;
    private final MissionPhotoReader missionPhotoReader;
    private final SamplePhotoFetcher samplePhotoFetcher;

    @Operation(summary = "예시 사진으로 사진 미션 제출 (체험 계정 전용)",
            description = "현장에 갈 수 없는 심사위원용입니다. 그 스팟의 한국관광공사 대표 사진을 서버가 받아와 "
                    + "일반 사진 제출과 똑같이 AI 판정합니다. 체험(DEMO)·관리자 계정만 쓸 수 있고, "
                    + "대표 사진이 없는 스팟이면 404 입니다.")
    @PostMapping("/missions/{missionId}/photo/sample")
    public ResponseEntity<ApiResponse<MissionSubmitResponse>> submitSamplePhoto(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long missionId,
            @RequestParam Long roomId) {
        String url = gamePlayService.samplePhotoUrl(userId, missionId, roomId);
        MissionPhotoReader.Image image = missionPhotoReader.readBytes(samplePhotoFetcher.fetch(url));
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.submitPhotoMission(
                userId, missionId, roomId, image.bytes(), image.contentType())));
    }

    @Operation(summary = "사진 인증 미션 제출",
            description = "이미지 파일을 올려 사진 계열(PHOTO/AR/VOICE) 미션을 제출합니다. "
                    + "도착 인증을 마친 스팟의 미션만 제출할 수 있습니다.")
    @PostMapping(value = "/missions/{missionId}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<MissionSubmitResponse>> submitMissionPhoto(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long missionId,
            @RequestParam Long roomId,
            @RequestPart("photo") MultipartFile photo) {
        MissionPhotoReader.Image image = missionPhotoReader.read(photo);
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.submitPhotoMission(
                userId, missionId, roomId, image.bytes(), image.contentType())));
    }

    @Operation(summary = "게임방 진행 현황", description = "게임방의 스팟별 진행 상태와 완료 미션 수, 총점을 조회합니다.")
    @GetMapping("/game-rooms/{roomId}/progress")
    public ResponseEntity<ApiResponse<RoomProgressResponse>> getRoomProgress(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long roomId) {
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.getRoomProgress(userId, roomId)));
    }

    @Operation(summary = "스팟 도착 인증", description = "GPS 위치로 스팟 도착을 인증하면 해당 스팟의 미션이 활성화됩니다. (skipGps=true 시 위치 검증 생략)")
    @PostMapping("/game-rooms/{roomId}/spots/{spotId}/arrive")
    public ResponseEntity<ApiResponse<SpotArriveResponse>> arriveSpot(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long roomId,
            @PathVariable Long spotId,
            @Valid @RequestBody SpotArriveRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.arriveSpot(userId, roomId, spotId, request)));
    }

    @Operation(summary = "스팟 미션 조회", description = "도착한 스팟의 미션 목록을 조회합니다. 정답은 포함되지 않습니다.")
    @GetMapping("/game-rooms/{roomId}/spots/{spotId}/missions")
    public ResponseEntity<ApiResponse<List<PlayMissionResponse>>> getSpotMissions(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long roomId,
            @PathVariable Long spotId) {
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.getSpotMissions(userId, roomId, spotId)));
    }

    @Operation(summary = "힌트 요청", description = "미션 힌트를 열람합니다. 최초 열람 시 감점이 예약됩니다.")
    @PostMapping("/missions/{missionId}/hint")
    public ResponseEntity<ApiResponse<HintResponse>> requestHint(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long missionId,
            @Valid @RequestBody HintRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.requestHint(userId, missionId, request)));
    }

    @Operation(summary = "미션 제출", description = "미션 답을 제출하면 서버가 채점하고 팀 점수에 반영합니다.")
    @PostMapping("/missions/{missionId}/submit")
    public ResponseEntity<ApiResponse<MissionSubmitResponse>> submitMission(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long missionId,
            @Valid @RequestBody MissionSubmitRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(gamePlayService.submitMission(userId, missionId, request)));
    }
}