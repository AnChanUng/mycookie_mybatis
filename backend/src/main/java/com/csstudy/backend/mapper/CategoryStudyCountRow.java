package com.csstudy.backend.mapper;

import lombok.Data;
import lombok.NoArgsConstructor;

// 과목별 학습한 문제 수 한 줄(QuestionMapper, UserQuestionProgressMapper 의 countStudiedByCategory)
@Data
@NoArgsConstructor
public class CategoryStudyCountRow {
    private String name;
    private long studiedCount;
}
