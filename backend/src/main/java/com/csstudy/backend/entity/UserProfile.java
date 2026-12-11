package com.csstudy.backend.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

// 마이페이지 프로필 꾸미기(대표 아이콘, 한 줄 소개, 관심 분야, 목표). 계정 하나에 한 줄.
// 기존 users 표를 바꾸지 않도록 따로 둔다

@Getter @Setter @NoArgsConstructor
public class UserProfile {

    private Long id;

    private Long userId;

    private String avatar;

    private String bio;

    // 관심 분야 키를 쉼표로 이어 저장한다(정해 둔 목록 안에서만, 최대 5개)

    private String interests;

    private String goal;

    // 등급이 오르면 열리는 카드 테마와 아이콘 테두리(MyProfileController의 THEMES · FRAMES 키)

    private String theme;

    private String frame;

    private Instant updatedAt;
}
