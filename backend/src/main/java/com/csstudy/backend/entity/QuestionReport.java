package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

// 문제에 대한 오류 제보. 복원 문제라 오타나 정답 오류가 섞일 수 있어 방문자가 바로 알릴 수 있게 한다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionReport {

    private Long id;

    // 로그인 없이 쓰는 사이트라 브라우저가 만든 익명 ID로 제보자를 구분한다

    private String visitorId;

    // 제보한 화면 경로

    private String path;

    // 문제 데이터가 프런트엔드에 있어서 DB 외래키가 아니라 문자열 ID로 받는다

    private String questionId;

    // 나중에 문제를 찾기 쉽도록 남겨 두는 지문 앞부분

    private String questionText;

    // answer(정답 오류) · typo(오타) · explain(해설) · etc(기타)

    private String kind;

    private String message;

    @Builder.Default

    private boolean handled = false;

    private LocalDate day;

    private Instant createdAt;
}
