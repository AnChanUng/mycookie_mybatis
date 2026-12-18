package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.Difficulty;
import com.csstudy.backend.entity.Question;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface QuestionMapper extends CrudMapper<Question, Long> {

    default Object idOf(Question e) { return e.getId(); }
    default void beforeInsert(Question e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); e.setUpdatedAt(LocalDateTime.now()); }
    default void beforeUpdate(Question e) { e.setUpdatedAt(LocalDateTime.now()); }

    // 응답에 과목 이름이 들어가므로 문제를 읽을 때 과목도 함께 가져온다(XML resultMap 의 association 이 채운다)

    // 과목(slug)에 속한 문제
    List<Question> findByCategorySlug(String slug);

    // 난이도가 같은 문제
    List<Question> findByDifficulty(Difficulty difficulty);

    // 제목이나 내용에 keyword 가 들어 있는 문제(대소문자 구분 없음)
    List<Question> searchByTitleOrContent(@Param("keyword") String keyword);

    // 학습 횟수가 count 보다 큰 문제 수
    long countByStudyCountGreaterThan(int count);

    // 과목에 속한 문제 수
    long countByCategoryId(Long categoryId);

    // 난이도별 문제 수
    long countByDifficulty(Difficulty difficulty);

    // 덜 학습한 문제부터 limit개(학습 횟수가 적은 순, 같으면 오래전에 학습했거나 한 번도 안 한 것 먼저)
    List<Question> findLeastStudied(int limit);

    // 한 과목 안에서 덜 학습한 문제부터 limit개
    List<Question> findLeastStudiedByCategory(@Param("slug") String slug, @Param("limit") int limit);

    // since 이후(포함)에 학습한 문제 수
    long countStudiedSince(@Param("since") LocalDateTime since);

    // 과목별 학습한 문제 수(과목 이름, 수), 많은 순
    List<CategoryStudyCountRow> countStudiedByCategory();

    // 학습 메일의 오늘의 질문을 사이트 문제 화면으로 잇는다(content 파일의 제목과 과목으로 찾는다)
    Optional<Question> findFirstByTitleAndCategorySlug(@Param("title") String title, @Param("slug") String slug);
}
