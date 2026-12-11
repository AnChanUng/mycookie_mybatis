package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.SecurityEvent;
import java.time.Instant;
import java.util.List;

@Mapper
public interface SecurityEventMapper extends CrudMapper<SecurityEvent, Long> {

    default Object idOf(SecurityEvent e) { return e.getId(); }

    // cutoff 보다 오래된 기록을 지운다
    long deleteByOccurredAtBefore(@Param("cutoff") Instant cutoff);

    // 최근 것부터 offset 줄을 건너뛰고 limit 개의 id
    List<Long> newestIds(@Param("limit") int limit, @Param("offset") int offset);

    // id 가 그 값 이하인 기록을 지운다
    long deleteByIdLessThanEqual(@Param("id") Long id);
}
