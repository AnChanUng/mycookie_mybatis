package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserQuestionProgress {

    private Long id;

    private User user;

    private Question question;

    @Builder.Default
    private int studyCount = 0;

    @Builder.Default
    private boolean bookmarked = false;

    private LocalDateTime lastStudiedAt;
}
