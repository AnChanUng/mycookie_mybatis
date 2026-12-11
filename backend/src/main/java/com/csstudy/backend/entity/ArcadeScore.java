package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;

// 숨은 오락실의 게임별 최고 기록. 한 방문자는 게임마다 한 줄만 가지며, 더 좋은 기록을 내면 그 줄을 고친다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArcadeScore {

    private Long id;

    // 순위판 이름. 난이도가 있는 게임은 mines-easy처럼 난이도까지 붙는다

    private String game;

    private String nickname;

    // 점수 · 걸린 초 · 뒤집은 횟수 · ms. 클수록 좋은지 작을수록 좋은지는 게임마다 다르다

    private long score;

    // 로그인 없이 쓰는 사이트라 브라우저가 만든 익명 ID로 같은 사람을 알아본다

    private String visitorId;

    // 한 곳에서 이름만 바꿔 순위판을 도배하는 것을 막는 용도. IP 원문은 남기지 않고 해시만 둔다

    private String ipHash;

    private Instant updatedAt;
}
