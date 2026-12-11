package com.csstudy.backend.entity;

import lombok.*;
import java.time.Instant;

// 채팅 메시지에 붙는 이모지 반응. kind는 lounge(전체 채팅) 또는 direct(1:1 대화)다.
// 기존 메시지 표는 건드리지 않도록 반응만 따로 둔다

@Getter @Setter @NoArgsConstructor
public class ChatReaction {
    private Long id;
    private String kind;
    private Long messageId;
    // 전체 채팅은 방문자 ID, 1:1 대화는 "u:계정ID"
    private String reactor;
    private String emoji;
    private Instant createdAt;
}
