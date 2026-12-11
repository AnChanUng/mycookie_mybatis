package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

// 메일로 보내는 1회용 링크 토큰(이메일 인증, 비밀번호 재설정). 원문은 메일에만 있고 DB에는 SHA-256 해시만 둔다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailToken {

    public enum Purpose { VERIFY_EMAIL, RESET_PASSWORD }

    private Long id;

    private String tokenHash;

    private User user;

    private Purpose purpose;

    // 인증할 주소(VERIFY_EMAIL) 또는 메일을 보낸 주소(RESET_PASSWORD)

    private String email;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
