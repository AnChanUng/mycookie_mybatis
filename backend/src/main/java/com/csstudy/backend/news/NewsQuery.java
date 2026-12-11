package com.csstudy.backend.news;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.Collection;

// 기업 소식을 찾을 때 거는 조건 묶음. 값이 null인 조건은 걸지 않는다.
// NewsHidden.visible()이 숨긴 회사와 글을 빼는 조건을 채워서 만들어 주고, 부르는 쪽이 나머지 조건을 이어 붙인다.
// 실제 SQL은 NewsArticleMapper.xml의 search, countSearch에 있다(최신순: 올린 시각, 번호 내림차순)
@Getter
@Setter
@Accessors(chain = true)
public class NewsQuery {

    // 숨긴 소스 키 또는 회사 이름. 둘 중 하나라도 맞으면 뺀다
    private Collection<String> hiddenNames;
    // 숨긴 글 주소(끝에 /가 있는 모양과 없는 모양 모두)
    private Collection<String> hiddenUrls;
    // 이 소스 키의 글만. 빈 목록이면 아무 글도 나오지 않는다
    private Collection<String> sourceKeys;
    private String company;
    // 제목(소문자로 바꾼 것)에 거는 LIKE 무늬. %, _는 \로 이스케이프해서 넣는다
    private String titlePattern;
    // 이 시각 이후(같은 시각 포함)에 올라온 글만
    private Instant since;

    // 한 번에 가져올 줄 수와 건너뛸 줄 수. countSearch에서는 쓰지 않는다
    private int limit = 20;
    private int offset;
}
