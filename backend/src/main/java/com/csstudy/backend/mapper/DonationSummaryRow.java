package com.csstudy.backend.mapper;

import lombok.Data;

import java.time.Instant;

// 기부 장부 목록 한 줄. 파일 본문(data)은 빼고 읽은 요약이다
@Data
public class DonationSummaryRow {
    private Long id;
    private Instant createdAt;
    private String kind;
    private String label;
    private String note;
    private String filename;
    private long size;
    private boolean handled;
}
