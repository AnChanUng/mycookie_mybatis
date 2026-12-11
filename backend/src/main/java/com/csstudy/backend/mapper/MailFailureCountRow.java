package com.csstudy.backend.mapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 메일 실패를 종류나 원인으로 묶어 센 한 줄
@Data @NoArgsConstructor @AllArgsConstructor
public class MailFailureCountRow {
    private String name;
    private long count;
}
