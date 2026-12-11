package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.Duel;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Mapper
public interface DuelMapper extends CrudMapper<Duel, Long> {

    default Object idOf(Duel e) { return e.getId(); }

    // 방 번호로 방을 찾는다
    Optional<Duel> findByCode(String code);

    // 방 줄을 잠그고 읽는다(for update). 트랜잭션이 끝날 때까지 같은 방을 잠그려는 다른 요청은 기다린다.
    // 반드시 @Transactional 안에서 부른다
    Optional<Duel> findForUpdate(@Param("code") String code);

    // 이미 쓰는 방 번호인지
    boolean existsByCode(String code);

    // 방 만들기 요청 키로 먼저 만든 방을 찾는다
    Optional<Duel> findByCreateKey(String createKey);

    // 최근에 열린 단체전 방
    List<Duel> findTop20ByOpenTrueAndCreatedAtAfterOrderByCreatedAtDesc(Instant after);

    // "한 판 더"로 열린 다음 방 번호만 적는다
    int updateNextCode(@Param("id") Long id, @Param("nextCode") String nextCode);
}
