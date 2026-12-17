package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 접속해 있는 사람들이 나누는 채팅 한 줄. 닉네임은 보낸 시점의 것을 그대로 남긴다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoungeMessage {

    private Long id;

    private String visitorId;

    private String clientId;

    private String nickname;

    private String text;

    // 한 곳에서의 도배를 막는 용도. IP 원문은 남기지 않고 해시만 둔다

    private String ipHash;

    private Instant createdAt;

    // 관리 권한 계정이 가린 시각. 가릴 때 text도 함께 비워서 내용이 DB와 응답 어디에도 남지 않는다
    private Instant deletedAt;
}
