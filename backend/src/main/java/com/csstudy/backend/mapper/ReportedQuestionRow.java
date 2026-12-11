package com.csstudy.backend.mapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 제보가 몰린 문제 한 줄: 문제 ID, 경로, 제보 수
@Data @NoArgsConstructor @AllArgsConstructor
public class ReportedQuestionRow {
    private String questionId;
    private String path;
    private long count;
}
