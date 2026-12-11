package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.ChatReaction;
import java.util.*;

@Mapper
public interface ChatReactionMapper extends CrudMapper<ChatReaction, Long> {

    default Object idOf(ChatReaction e) { return e.getId(); }

    // 여러 메시지에 달린 반응을 단 순서대로. messageIds가 비어 있으면 빈 목록
    List<ChatReaction> findByKindAndMessageIdInOrderByIdAsc(String kind, Collection<Long> messageIds);

    // 한 사람이 한 메시지에 단 그 이모지 반응
    Optional<ChatReaction> findByKindAndMessageIdAndReactorAndEmoji(String kind, Long messageId, String reactor, String emoji);

    // 한 메시지에 달린 반응을 모두 지운다
    void deleteByKindAndMessageId(String kind, Long messageId);
}
