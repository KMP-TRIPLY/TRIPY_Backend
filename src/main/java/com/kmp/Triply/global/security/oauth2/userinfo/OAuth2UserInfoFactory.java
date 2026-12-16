package com.kmp.Triply.global.security.oauth2.userinfo;

import com.kmp.Triply.domain.user.entity.SocialProvider;

import java.util.Map;

public class OAuth2UserInfoFactory {

    public static OAuth2UserInfo of(SocialProvider provider, Map<String, Object> attributes) {
        return switch (provider) {
            case KAKAO -> new KakaoOAuth2UserInfo(attributes);
            case NAVER -> new NaverOAuth2UserInfo(attributes);
            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            // 체험 계정은 POST /api/auth/demo 로만 만든다. 소셜 로그인 경로로는 들어올 수 없다.
            case DEMO -> throw new IllegalArgumentException("DEMO 는 소셜 로그인 제공자가 아닙니다.");
        };
    }
}