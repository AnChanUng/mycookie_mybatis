package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.Answer;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AnswerMapper extends CrudMapper<Answer, Long> {

    default Object idOf(Answer e) { return e.getId(); }
    default void beforeInsert(Answer e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }

    // 한 문제의 채점 기록, 최근 것부터
    List<Answer> findByQuestionIdOrderByCreatedAtDesc(Long questionId);

    // 한 문제에 대한 한 사용자의 채점 기록, 최근 것부터
    List<Answer> findByQuestionIdAndUserIdOrderByCreatedAtDesc(Long questionId, Long userId);

    // 한 사용자의 채점 기록, 최근 것부터
    List<Answer> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 한 문제의 평균 점수. 기록이 없으면 null
    Double findAverageScoreByQuestionId(@Param("questionId") Long questionId);

    // 점수가 score 이상인 기록 수
    long countByScoreGreaterThanEqual(int score);

    // 점수가 minScore 이상 maxScore 이하인 기록 수
    long countByScoreBetween(int minScore, int maxScore);

    // 점수가 score 미만인 기록 수
    long countByScoreLessThan(int score);
}
