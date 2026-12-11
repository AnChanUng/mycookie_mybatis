package com.csstudy.backend.news;

import lombok.*;

import java.time.Instant;

// 기업이 공개한 글의 제목, 링크, 짧은 요약. 본문은 저장하지 않고 원문으로 연결한다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsArticle {

    private Long id;

    private String sourceKey;

    private String company;

    private String sourceName;

    // 추적 값을 뺀 주소의 SHA-256. 같은 글이 두 번 들어오지 않게 한다

    private String urlHash;

    private String url;

    private String title;

    private String summary;

    private Instant publishedAt;

    private Instant fetchedAt;

    // 글의 대표 이미지 원래 주소(NewsImages가 고른 곳만). 없으면 null이고 화면은 회사 색 타일을 보여 준다

    private String imageUrl;

    // 대표 이미지를 찾아봤는지. null이면 아직 안 찾은 글이라 다음 수집 때 찾는다(이미지가 없어도 true)

    private Boolean imageChecked;
}
