package com.csstudy.backend.entity;

import lombok.*;
import java.time.Instant;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SecurityEvent {
    private Long id;
    private String ip;
    private String userAgent;
    private String method;
    private String path;
    private String reason;
    private int status;
    private int requestsInWindow;
    private Instant occurredAt;
}
