package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.LoungeMessage;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Mapper
public interface LoungeMessageMapper extends CrudMapper<LoungeMessage, Long> {

    default Object idOf(LoungeMessage e) { return e.getId(); }


    // 최근 글부터 limit개
    List<LoungeMessage> findByOrderByIdDesc(int limit);

    // 같은 사람이 같은 clientId로 이미 보낸 글(다시 보내기 확인용)
    Optional<LoungeMessage> findByVisitorIdAndClientId(String visitorId, String clientId);

    // cutoff보다 먼저 쓴 글을 지우고 지운 줄 수를 돌려준다
    long deleteByCreatedAtBefore(Instant cutoff);
}
