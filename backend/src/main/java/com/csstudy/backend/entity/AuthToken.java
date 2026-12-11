package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthToken {

    private Long id;

    // 토큰 원문은 저장하지 않고 SHA-256 해시만 저장한다

    private String tokenHash;

    private User user;

    private LocalDateTime createdAt;
}
