package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

// 구독 메일로 하루에 하나씩 보내는 학습 세트(오늘의 문제 + 오늘의 CS + 기술블로그).
// 내용은 JSON 그대로 두고, day 순서대로 구독자마다 한 세트씩 보낸다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsletterDailySet {

    private Long id;

    private int dayNo;

    private String content;

    private LocalDateTime updatedAt;
}
