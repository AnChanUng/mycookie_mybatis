package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 포인트가 들어오고 나간 기록. 잔액은 PointAccount에 두고, 여기는 내역 화면과 확인용이다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointHistory {

    public enum Reason { ATTEND, SOLVED, TIER_UP, QUEST, PURCHASE }

    private Long id;

    private Long userId;

    // 들어오면 양수, 쓰면 음수

    private long amount;

    private Reason reason;

    private String memo;

    private Instant createdAt;
}
