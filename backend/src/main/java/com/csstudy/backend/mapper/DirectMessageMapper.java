package com.csstudy.backend.mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.DirectMessage;
import java.time.Instant;
import java.util.*;
@Mapper
public interface DirectMessageMapper extends CrudMapper<DirectMessage, Long> {

    default Object idOf(DirectMessage e) { return e.getId(); }

    // 한 대화의 최근 메시지 100개. 최근 것부터
    List<DirectMessage> findTop100ByThreadIdOrderByIdDesc(Long id);
    // 같은 사람이 같은 clientId로 이미 보낸 메시지(다시 보내기 확인용)
    Optional<DirectMessage> findBySenderIdAndClientId(Long sender, String client);
    // 그 사람이 마지막으로 보낸 메시지
    Optional<DirectMessage> findTopBySenderIdOrderByIdDesc(Long sender);
    // 그 대화의 마지막 메시지
    Optional<DirectMessage> findTopByThreadIdOrderByIdDesc(Long thread);
    // 그 대화에서 상대가 보냈고 아직 읽지 않은 메시지 수
    long countByThreadIdAndSenderIdNotAndReadAtIsNull(Long thread, Long sender);
    // 상대가 보낸 메시지 가운데 last번까지를 읽은 것으로 표시한다
    void markRead(@Param("thread") Long thread, @Param("me") Long me, @Param("last") Long last, @Param("at") Instant at);
}
