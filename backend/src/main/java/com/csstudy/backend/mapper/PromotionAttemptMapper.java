package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.PromotionAttempt;

import java.util.Optional;

@Mapper
public interface PromotionAttemptMapper extends CrudMapper<PromotionAttempt, String> {

    default Object idOf(PromotionAttempt e) { return e.getId(); }
    default boolean assignedId() { return true; }

    // 채점하는 동안 같은 응시가 두 번 처리되지 않도록 잠그고 읽는다
    Optional<PromotionAttempt> findForUpdate(@Param("id") String id, @Param("key") String key);

    // 본인(subjectKey)의 응시만 찾는다
    Optional<PromotionAttempt> findByIdAndSubjectKey(@Param("id") String id, @Param("subjectKey") String subjectKey);
}
