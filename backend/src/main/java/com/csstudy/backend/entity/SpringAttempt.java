package com.csstudy.backend.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

// Spring 서술형 답안 하나(표 spring_written_attempts). 채점 결과는 JSON 글자로 둔다
@Getter
@Setter
@NoArgsConstructor
public class SpringAttempt {
    private String id;
    private Long ownerId;
    private Long version;
    private String question;
    private String prompt;
    private String answer;
    private String gradeJson;
    private Instant created;
    private String status;
    private String reason;
    private String review;
}
