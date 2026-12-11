package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.UserQuestionProgress;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface UserQuestionProgressMapper extends CrudMapper<UserQuestionProgress, Long> {

    default Object idOf(UserQuestionProgress e) { return e.getId(); }

    // 한 사용자의 한 문제 학습 기록
    Optional<UserQuestionProgress> findByUserIdAndQuestionId(Long userId, Long questionId);

    // 한 사용자의 학습 기록 전부
    List<UserQuestionProgress> findByUserId(Long userId);

    // 한 사용자가 북마크한 기록
    List<UserQuestionProgress> findByUserIdAndBookmarkedTrue(Long userId);

    // 한 사용자의 학습 횟수가 count 보다 큰 문제 수
    long countByUserIdAndStudyCountGreaterThan(Long userId, int count);

    // 한 사용자가 since 이후(포함)에 학습한 문제 수
    long countStudiedSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    // 한 사용자의 과목별 학습한 문제 수(과목 이름, 수), 많은 순
    List<CategoryStudyCountRow> countStudiedByCategory(@Param("userId") Long userId);
}
