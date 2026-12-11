package com.csstudy.backend.entity;
import lombok.*;
import java.time.Instant;
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PromotionAttempt {
    private String id;
    private String subjectKey;
    private String questions;
    private String result;
    private Instant startedAt;
}
