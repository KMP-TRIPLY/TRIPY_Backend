package com.kmp.Triply.domain.user.entity;

public enum SocialProvider {
    KAKAO, NAVER, GOOGLE,
    /** 소셜 로그인이 아닌 심사·체험용 계정 (POST /api/auth/demo) */
    DEMO
}