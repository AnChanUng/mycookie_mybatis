package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 포인트 상점에서 산 꾸미기 아이템(테마 · 아이콘 · 테두리). 한 번 사면 계속 쓴다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserItem {

    private Long id;

    private Long userId;

    // "theme:sakura", "avatar:🦄", "frame:rainbow"처럼 종류:값

    private String itemKey;

    // 살 때의 가격

    private long price;

    private Instant createdAt;
}
