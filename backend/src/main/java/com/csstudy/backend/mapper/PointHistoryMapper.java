package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.PointHistory;

import java.util.List;

@Mapper
public interface PointHistoryMapper extends CrudMapper<PointHistory, Long> {

    default Object idOf(PointHistory e) { return e.getId(); }

    // 한 계정의 최근 포인트 내역 30건
    List<PointHistory> findTop30ByUserIdOrderByIdDesc(Long userId);
}
