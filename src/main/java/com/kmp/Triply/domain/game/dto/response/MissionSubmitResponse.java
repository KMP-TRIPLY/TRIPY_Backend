package com.kmp.Triply.domain.game.dto.response;

import com.kmp.Triply.domain.game.entity.AttemptResult;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(toBuilder = true)
public class MissionSubmitResponse {

    private Long missionId;
    private AttemptResult result;
    private boolean correct;
    private int scoreEarned;
    private boolean hintUsed;
    private int teamTotalScore;
    private boolean spotCompleted;
    private Long nextSpotId;

    // ----- 사진 미션만 채운다 (퀴즈·NFC 는 null) -----
    /** AI 사진 판정 결과. correct 와 다를 수 있다: 체험 계정은 불통과여도 진행한다 */
    private Boolean aiPassed;
    /** AI 가 그렇게 판정한 이유 한 문장 */
    private String aiReason;
    /** 체험 계정이라 AI 불통과였지만 진행시킨 경우 true */
    private boolean demoPassThrough;
}