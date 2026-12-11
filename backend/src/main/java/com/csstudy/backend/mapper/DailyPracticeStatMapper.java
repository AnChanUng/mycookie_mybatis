package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.DailyPracticeStat;

import java.util.List;

@Mapper
public interface DailyPracticeStatMapper extends CrudMapper<DailyPracticeStat, Integer> {

    default Object idOf(DailyPracticeStat e) { return e.getDayNo(); }
    default boolean assignedId() { return true; }

    // 그 세트를 연 횟수를 1 올린다. 바뀐 줄 수(행이 없으면 0)를 돌려준다
    int addOpen(@Param("day") int day);

    // 그 세트를 끝까지 푼 횟수를 1 올린다. 바뀐 줄 수(행이 없으면 0)를 돌려준다
    int addFinish(@Param("day") int day);
}
