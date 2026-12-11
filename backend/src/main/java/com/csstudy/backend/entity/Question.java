package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    private Long id;

    private Category category;

    private String title;

    private String content;

    private String answer;

    private Difficulty difficulty;

    private String tags;

    @Builder.Default
    private boolean isBookmarked = false;

    @Builder.Default
    private int studyCount = 0;

    private LocalDateTime lastStudiedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
