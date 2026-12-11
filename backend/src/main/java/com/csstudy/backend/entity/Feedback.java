package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

// 사이트 전체에 대한 건의 · 버그 제보. GitHub 이슈로도 올리지만, 키가 없거나 실패해도 여기에는 남는다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feedback {

    private Long id;

    // feature(기능개발) · bug(버그)

    private String kind;

    private String title;

    private String content;

    // 제보한 화면 경로(버그 재현에 쓴다)

    private String path;

    private String userAgent;

    // 로그인하지 않아도 보낼 수 있어서 브라우저의 익명 ID로 하루 제보 수를 센다

    private String visitorId;

    // 로그인한 사람이면 닉네임(이슈 본문에는 넣지 않는다)

    private String nickname;

    private Integer issueNumber;

    private String issueUrl;

    // 이슈 제목 앞 순번(#순번). 제보 화면에 바로 보여 준다. 순번을 못 정했으면 비어 있다

    private Integer issueSeq;

    // Mattermost로 알린 시각(다시 처리할 때 두 번 알리지 않는다)

    private Instant notifiedAt;

    private LocalDate day;

    private Instant createdAt;
}
