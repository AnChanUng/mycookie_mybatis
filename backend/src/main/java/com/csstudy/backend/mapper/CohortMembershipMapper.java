package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.CohortMembership;

import java.util.List;

@Mapper
public interface CohortMembershipMapper extends CrudMapper<CohortMembership, String> {

    default Object idOf(CohortMembership e) { return e.getSubjectKey(); }
    default boolean assignedId() { return true; }

    // 한 계정에 묶인 기수 소속 줄
    List<CohortMembership> findByUserId(Long userId);
}
