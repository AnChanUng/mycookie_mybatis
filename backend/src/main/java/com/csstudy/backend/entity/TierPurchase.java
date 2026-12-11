package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 등급 구매 주문. 결제가 끝나면(PAID) 그 등급을 계정의 최소 등급(TierAward)으로 올린다.
// 풀이 수로 정해지는 티어 기준은 그대로 두고, 결제한 등급 아래로만 내려가지 않게 한다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TierPurchase {

    public enum Status { READY, PAID, FAILED }

    private Long id;

    // 토스페이먼츠에 넘기는 주문 번호(우리가 만든다)

    private String orderId;

    private Long userId;

    private UserTier tier;

    // 주문을 만들 때의 가격. 결제 승인 때 이 값과 다르면 거절한다(금액 조작 방지)

    private Long amount;

    private Status status;

    private String paymentKey;

    private String method;

    private Instant createdAt;

    private Instant paidAt;
}
