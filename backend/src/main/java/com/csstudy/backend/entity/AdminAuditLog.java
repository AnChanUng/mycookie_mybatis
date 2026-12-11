package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 관리자가 한 작업 기록(계정 생성, 권한 부여 등). 비밀번호나 키 같은 값은 남기지 않는다

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AdminAuditLog {

    private Long id;

    private Instant at;

    // 누가: 관리자 계정 닉네임, 또는 홈서버의 관리자 키로 한 작업이면 "홈서버(관리자 키)"

    private String actor;

    private String action;

    private String target;
}
