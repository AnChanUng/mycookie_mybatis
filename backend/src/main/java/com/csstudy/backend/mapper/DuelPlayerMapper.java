package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.csstudy.backend.entity.DuelPlayer;

import java.util.List;
import java.util.Optional;

@Mapper
public interface DuelPlayerMapper extends CrudMapper<DuelPlayer, Long> {

    default Object idOf(DuelPlayer e) { return e.getId(); }

    // 한 방에 들어온 사람들
    List<DuelPlayer> findByDuelCode(String duelCode);

    // 한 방문자가 들어갔던 방들. 최근에 고친 순
    List<DuelPlayer> findByVisitorIdOrderByUpdatedAtDesc(String visitorId);

    // 한 방에서 한 방문자의 줄
    Optional<DuelPlayer> findByDuelCodeAndVisitorId(String duelCode, String visitorId);

    // 한 방에 들어온 사람 수
    long countByDuelCode(String duelCode);
}
