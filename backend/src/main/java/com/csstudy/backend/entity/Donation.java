package com.csstudy.backend.entity;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

// 사이트의 "자료 기부"로 올라온 복기·요약 자료. 파일 내용까지 DB에 담아 두고,
// 저장소 커밋은 이 자료로 문제를 만들 때 함께 한다

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    private Long id;

    // 로그인 없이 쓰는 사이트라 브라우저가 만든 익명 ID로 기부자를 구분한다

    private String visitorId;

    // public(공기업 필기) · major(전공필기). 저장소의 어느 폴더로 갈지 정한다

    private String kind;

    private String label;

    private String note;

    private String filename;

    private String contentType;

    private long size;

    // 파일 본문. 자료가 크지 않아 별도 저장소 없이 DB에 그대로 둔다


    private byte[] data;

    // 이 자료로 문제은행을 만들고 저장소에 커밋했는지
    @Builder.Default

    private boolean handled = false;

    private LocalDate day;

    private Instant createdAt;
}
