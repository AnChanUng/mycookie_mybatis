package com.csstudy.backend.mapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// 날짜별 집계 한 줄: 날짜, 횟수, 방문자 수
@Data @NoArgsConstructor @AllArgsConstructor
public class UsageDayRow {
    private LocalDate day;
    private long count;
    private long visitors;
}
