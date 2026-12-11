package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.MembershipRollout;

@Mapper
public interface MembershipRolloutMapper extends CrudMapper<MembershipRollout, Long> {

    default Object idOf(MembershipRollout e) { return e.getId(); }
    default boolean assignedId() { return true; }
}
