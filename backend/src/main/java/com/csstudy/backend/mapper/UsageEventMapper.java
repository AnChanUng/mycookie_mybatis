package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.UsageEvent;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface UsageEventMapper extends CrudMapper<UsageEvent, Long> {

    default Object idOf(UsageEvent e) { return e.getId(); }

    // 공개 지표용 날짜별 방문자 수(관리자 화면 열람은 뺀다). count 는 채우지 않는다
    List<UsageDayRow> publicDailyVisitors(@Param("from") LocalDate from, @Param("through") LocalDate through);

    // 공개 지표용 기간 안 방문자 수
    long publicVisitors(@Param("from") LocalDate from, @Param("through") LocalDate through);

    // 공개 지표용 기간 안 열람 수
    long publicPageViews(@Param("from") LocalDate from, @Param("through") LocalDate through);

    // 공개 지표용 누적 풀이 완료 수
    long publicExamCompletions(@Param("through") LocalDate through);

    // [방문자, 문제집(경로), 문제 수] 같은 문제집은 여러 번 풀어도 가장 많이 푼 한 번만 센다.
    // 코딩 문제(cospro)의 total은 테스트 케이스 수라서 한 문제로 센다
    List<UsageSolvedRow> solvedCounts();
}
