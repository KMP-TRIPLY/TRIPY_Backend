package com.kmp.Triply.domain.user.entity;

public enum Role {
    USER, ADMIN,
    /** 심사·체험용 계정. 현장 GPS 인증을 건너뛸 수 있고, 랭킹·쿠폰에서 빠지며 하루 뒤 정리된다. */
    DEMO
}