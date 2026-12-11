package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 메일 발송에 실패한 기록. 어떤 메일이 왜 실패했는지 확인하려고 30일만 보관한다(받는 주소와 오류 요약만, 본문은 남기지 않는다)

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MailFailure {

    private Long id;

    private Instant at;

    // 받는 주소

    private String recipient;

    // 어떤 메일인지: 인증 번호, 학습 메일, 비밀번호 재설정, 이메일 인증, 기타

    private String kind;

    private String subject;

    // 오류 요약(예외 이름과 짧은 메시지)

    private String reason;
}
