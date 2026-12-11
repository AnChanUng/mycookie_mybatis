package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

// 학습 메일 문제에 나온 개념 하나. 메일에는 term과 summary(한 줄 정리)만 넣고,
// 자세한 설명 · 심화 학습 질문 · 공식 문서(content, JSON)는 개념 페이지(/concepts/{slug})에서 보여 준다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsletterConcept {

    private Long id;

    private String slug;

    private String term;

    private String summary;

    private String content;

    private LocalDateTime updatedAt;
}
