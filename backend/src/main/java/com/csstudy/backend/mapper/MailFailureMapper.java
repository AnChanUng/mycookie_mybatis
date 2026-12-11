package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.MailFailure;

import java.time.Instant;
import java.util.List;

@Mapper
public interface MailFailureMapper extends CrudMapper<MailFailure, Long> {

    default Object idOf(MailFailure e) { return e.getId(); }

    // since 뒤에 난 실패 수
    long countByAtAfter(@Param("since") Instant since);

    // since 뒤에 난 실패를 종류별로 센다
    List<MailFailureCountRow> countByKindSince(@Param("since") Instant since);

    // 최근 실패 원인 상위(많은 순) limit 줄
    List<MailFailureCountRow> topReasonsSince(@Param("since") Instant since, @Param("limit") int limit);

    // before 보다 오래된 실패 기록을 지운다
    int deleteOlderThan(@Param("before") Instant before);
}
