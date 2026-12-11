package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.TierAward;

import java.util.Optional;

@Mapper
public interface TierAwardMapper extends CrudMapper<TierAward, String> {

    default Object idOf(TierAward e) { return e.getSubjectKey(); }
    default boolean assignedId() { return true; }

    // 등급을 올리는 동안 그 대상의 줄을 잠그고 읽는다
    Optional<TierAward> findForUpdate(@Param("key") String key);
}
