package com.csstudy.backend.reels;

import lombok.*;

import java.time.Instant;

// 인스타그램 계정에 올라간 릴스 한 편. 첫 화면 Shorts 줄이 이 주소로 인스타그램 재생기를 띄운다.
// 영상이나 썸네일은 저장하지 않고(인스타그램 주소는 시간이 지나면 바뀐다) 게시물 주소, 게시 시각, 조회수만 둔다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstagramReel {

    private Long id;

    // 인스타그램이 매긴 게시물 번호. 같은 릴스가 두 번 들어오지 않게 한다

    private String mediaId;

    // https://www.instagram.com/reel/코드/ 모양의 게시물 주소

    private String permalink;

    private Instant publishedAt;

    private Instant fetchedAt;

    // 인스타그램 인사이트의 조회수(views). 아직 못 읽었으면 비어 있다
    private Long views;

    // 조회수를 마지막으로 읽은 시각. 한 시간보다 자주 다시 묻지 않는다

    private Instant viewsAt;
}
