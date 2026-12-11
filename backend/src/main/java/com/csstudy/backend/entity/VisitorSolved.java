package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 방문자의 브라우저가 알려 준 "지금까지 푼 문제 수". 같은 문제를 여러 번 풀어도 한 문제로 센 값이다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitorSolved {

    private Long id;

    private String visitorId;

    private int count;

    // 동기화 계정에 로그인한 기기면 그 계정. 같은 계정의 기기들은 순위에서 한 사람으로 합친다

    private Long userId;

    private Instant updatedAt;
}
