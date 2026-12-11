package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.QuestionReport;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface QuestionReportMapper extends CrudMapper<QuestionReport, Long> {

    default Object idOf(QuestionReport e) { return e.getId(); }

    // 처리 안 한 제보를 먼저, 그 안에서는 최근 것부터 limit 줄
    List<QuestionReport> findByOrderByHandledAscIdDesc(@Param("limit") int limit);

    // 아직 처리하지 않은 제보 수
    long countByHandledFalse();

    // 한 방문자가 하루에 보낼 수 있는 제보 수를 막는 데 쓴다
    long countByVisitorIdAndDay(@Param("visitorId") String visitorId, @Param("day") LocalDate day);

    // 같은 문제에 이미 처리하지 않은 제보가 있으면 중복으로 보고 더 받지 않는다
    boolean existsByQuestionIdAndPathAndHandledFalse(@Param("questionId") String questionId, @Param("path") String path);

    // [문제 ID, 경로, 제보 수] 제보가 몰린 문제부터 limit 줄
    List<ReportedQuestionRow> topReported(@Param("limit") int limit);

    // from 날부터 들어온 제보 수
    long countSince(@Param("from") LocalDate from);
}
