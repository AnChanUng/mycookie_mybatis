package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    private Long id;

    private String nickname;

    private String password;

    // 소셜 가입으로 만든 계정은 사용자가 모르는 임의 비밀번호를 갖는다(false). null은 기존 계정이라 직접 정한 비밀번호

    private Boolean passwordSet;

    public boolean hasOwnPassword() {
        return !Boolean.FALSE.equals(passwordSet);
    }

    // 인증을 마친 이메일만 저장한다(비밀번호 재설정 메일을 받는 주소). 인증 전 주소는 email_tokens에만 있다

    private String email;

    private UserTier baseTier;

    private LocalDateTime createdAt;
}
