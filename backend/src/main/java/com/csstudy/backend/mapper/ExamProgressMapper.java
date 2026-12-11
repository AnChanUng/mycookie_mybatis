package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.ExamProgress;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface ExamProgressMapper extends CrudMapper<ExamProgress, Long> {

    default Object idOf(ExamProgress e) { return e.getId(); }
    default void beforeInsert(ExamProgress e) { e.setUpdatedAt(LocalDateTime.now()); }
    default void beforeUpdate(ExamProgress e) { e.setUpdatedAt(LocalDateTime.now()); }

    // 한 사용자의 한 문제은행 풀이 기록
    Optional<ExamProgress> findByUserIdAndCompany(Long userId, String company);

    // 한 사용자의 풀이 기록 전부
    List<ExamProgress> findByUserId(Long userId);

    // 저장해 둔 푼 문제 수의 합. 큰 JSON을 불러와 파싱하지 않고 DB에서 더한다
    long sumSolvedCount(@Param("userId") Long userId);

    // 푼 문제 수를 아직 계산해 두지 않은 예전 행
    List<ExamProgress> findByUserIdAndSolvedCountIsNull(Long userId);

    // 모든 기록의 사용자 ID와 풀이 기록(JSON)
    List<ExamProgressDataRow> dataByUser();
}
