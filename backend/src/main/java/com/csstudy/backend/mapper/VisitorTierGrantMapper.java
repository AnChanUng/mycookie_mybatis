package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.VisitorTierGrant;

@Mapper
public interface VisitorTierGrantMapper extends CrudMapper<VisitorTierGrant, String> {

    default Object idOf(VisitorTierGrant e) { return e.getVisitorId(); }
    default boolean assignedId() { return true; }
}
