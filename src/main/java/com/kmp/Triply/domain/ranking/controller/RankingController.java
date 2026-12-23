package com.kmp.Triply.domain.ranking.controller;

import com.kmp.Triply.domain.ranking.dto.request.RankingMode;
import com.kmp.Triply.domain.ranking.dto.response.RankingResponse;
import com.kmp.Triply.domain.ranking.service.RankingService;
import com.kmp.Triply.global.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Ranking", description = "랭킹 API")
@RestController
@RequestMapping("/api/rankings")
@RequiredArgsConstructor
public class RankingController {

    private final RankingService rankingService;

    @Operation(summary = "게임방 멤버별 점수 순위 조회",
            description = "게임방 안에서 멤버별 점수 순위를 조회합니다. 진행 중이면 실시간 순위이고, "
                    + "종료된 방이면 그대로 최종 순위가 됩니다 — 결과 화면도 이 API 를 씁니다. "
                    + "아직 시작하지 않은 방(WAITING)은 조회할 수 없습니다.")
    @GetMapping("/live")
    public ResponseEntity<ApiResponse<RankingResponse>> getLiveRankings(
            @RequestParam Long gameRoomId) {
        return ResponseEntity.ok(ApiResponse.ok(rankingService.getLiveRankings(gameRoomId)));
    }

    @Operation(summary = "코스별 최종 랭킹 조회", description = "코스 기준 종료된 게임의 방별(ROOM)/개인별(PERSONAL) 최종 랭킹을 조회합니다. "
            + "체험(DEMO) 계정으로 보면 체험 방끼리의 순위가, 그 밖에는 일반 방끼리의 순위가 나옵니다.")
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<ApiResponse<RankingResponse>> getCourseRankings(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "ROOM") RankingMode mode) {
        return ResponseEntity.ok(ApiResponse.ok(rankingService.getCourseRankings(courseId, mode, userId)));
    }
}
