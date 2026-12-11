package com.csstudy.backend.news;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.mapper.CrudMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Mapper
public interface WeeklyPickMapper extends CrudMapper<WeeklyPick, Long> {

    default Object idOf(WeeklyPick e) { return e.getId(); }
    default void beforeInsert(WeeklyPick e) { if (e.getCreatedAt() == null) e.setCreatedAt(Instant.now()); }

    // 그 주의 추천을 순위대로
    List<WeeklyPick> findByWeekStartOrderByRankAsc(LocalDate weekStart);

    // 그 주의 추천이 이미 있는지
    boolean existsByWeekStart(LocalDate weekStart);

    // 그 주의 추천을 모두 지운다. 지운 줄 수를 돌려준다
    int deleteWeek(@Param("weekStart") LocalDate weekStart);
}
