package com.csstudy.backend.entity;

import lombok.*;
import java.time.Instant;

@Getter @Setter @NoArgsConstructor
public class DirectMessage {
    private Long id;
    private Long threadId;
    private Long senderId;
    private String clientId;
    private String text;
    private Instant createdAt;
    private Instant readAt;
}
