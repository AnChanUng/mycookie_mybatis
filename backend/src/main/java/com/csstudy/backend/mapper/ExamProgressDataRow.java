package com.csstudy.backend.mapper;

import lombok.Data;
import lombok.NoArgsConstructor;

// 사용자 ID와 문제은행 풀이 기록(JSON) 한 줄(ExamProgressMapper.dataByUser)
@Data
@NoArgsConstructor
public class ExamProgressDataRow {
    private Long userId;
    private String data;
}
