package com.kmp.Triply.domain.user.dto.response;

import com.kmp.Triply.domain.user.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String nickname;
    private String profileImage;
    /** USER / ADMIN / DEMO. 프론트는 DEMO 일 때 체험 모드 배너와 "이 장소로 이동" 버튼을 보여준다. */
    private String role;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .profileImage(user.getProfileImg())
                .role(user.getRole().name())
                .build();
    }
}