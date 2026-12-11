package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.VisitorSolved;

import java.util.Optional;
import java.util.List;

@Mapper
public interface VisitorSolvedMapper extends CrudMapper<VisitorSolved, Long> {

    default Object idOf(VisitorSolved e) { return e.getId(); }

    // 방문자 번호로 푼 문제 수 줄을 찾는다
    Optional<VisitorSolved> findByVisitorId(String visitorId);

    // 같은 계정에 묶인 기기들의 줄
    List<VisitorSolved> findByUserId(Long userId);
}
