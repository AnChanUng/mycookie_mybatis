package com.csstudy.backend.entity;

import lombok.*;
import java.time.Instant;

// Internal roster, intentionally not associated with any public response DTO.

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CohortMembership {
    private String subjectKey;
    private Long userId;
    private String visitorId;
    private String program;
    private int generation;
    private String campus;
    private int classNumber;
    private Instant capturedAt;
}
