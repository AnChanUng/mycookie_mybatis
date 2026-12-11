package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 로그인 없이 쓰는 사이트에서 방문자가 정한 닉네임. 채팅과 매일 푼 사람 순위에 같은 이름으로 나온다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitorProfile {

    private Long id;

    private String visitorId;

    private String nickname;

    private Instant updatedAt;
}
