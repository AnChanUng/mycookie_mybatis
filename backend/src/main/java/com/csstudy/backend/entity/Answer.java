package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Answer {

    private Long id;

    private Question question;

    private User user;

    private String userAnswer;

    private int score;

    private String feedback;

    private String matchedKeywords;

    private String missedKeywords;

    private LocalDateTime createdAt;
}
