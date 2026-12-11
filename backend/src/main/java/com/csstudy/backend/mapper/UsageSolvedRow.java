package com.csstudy.backend.mapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 방문자가 문제집 하나에서 푼 문제 수 한 줄: 방문자, 문제집(경로), 문제 수
@Data @NoArgsConstructor @AllArgsConstructor
public class UsageSolvedRow {
    private String visitorId;
    private String path;
    private long count;
}
