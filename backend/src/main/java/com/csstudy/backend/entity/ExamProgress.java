package com.csstudy.backend.entity;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamProgress {

    private Long id;

    private User user;

    private String company;

    private String data;

    // data에서 한 번이라도 푼 문제 수. 저장할 때 계산해 두고, 등급 계산은 JSON을 다시 읽지 않고 이 값을 더한다.
    // 이 컬럼이 생기기 전에 저장된 행은 값이 없어서 처음 읽을 때 계산한다

    private Integer solvedCount;

    private LocalDateTime updatedAt;
}
