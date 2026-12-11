package com.csstudy.backend.news;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

// "이번 주 읽을거리" 추천 한 칸. 매주(월요일 시작) LLM이 지난 일주일 기술블로그 글에서 고른 글과 한 줄 이유를 둔다.
// 글 자체는 news_articles에 있고 여기에는 몇 번째 추천인지와 이유, 주제만 둔다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklyPick {

    private Long id;

    // 그 주 월요일(한국 시간)

    private LocalDate weekStart;

    private int rank;

    private Long articleId;

    // 왜 읽으면 좋은지 한 문장

    private String reason;

    // 핵심 주제 1~3개, 쉼표로 잇는다

    private String topics;

    private Instant createdAt;
}
