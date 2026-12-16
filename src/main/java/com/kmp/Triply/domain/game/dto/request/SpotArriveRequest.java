package com.kmp.Triply.domain.game.dto.request;

import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class SpotArriveRequest {

    // 현재 위치 (skipGps=true 이면 생략 가능)
    private BigDecimal lat;
    private BigDecimal lng;

    // GPS 우회 플래그. 체험(DEMO)·관리자 계정만 쓸 수 있고, 일반 계정이 보내면 403(GPS_REQUIRED).
    private boolean skipGps;
}