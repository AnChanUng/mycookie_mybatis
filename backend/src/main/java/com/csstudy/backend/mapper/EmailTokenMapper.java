package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.csstudy.backend.entity.EmailToken;

import java.time.LocalDateTime;
import java.util.Optional;

@Mapper
public interface EmailTokenMapper extends CrudMapper<EmailToken, Long> {

    default Object idOf(EmailToken e) { return e.getId(); }

    default void beforeInsert(EmailToken e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }

    // 같은 링크를 두 번 눌러도 한 번만 쓰이게 행을 잠근다
    // 토큰 해시로 찾으면서 그 줄을 잠근다(for update). 트랜잭션 안에서 부른다
    Optional<EmailToken> findForUpdate(@Param("hash") String hash);

    // 그 계정이 그 목적으로 가장 최근에 받은 토큰
    Optional<EmailToken> findTopByUserIdAndPurposeOrderByCreatedAtDesc(@Param("userId") Long userId, @Param("purpose") EmailToken.Purpose purpose);

    // 그 계정의 그 목적 토큰을 모두 지운다
    void deleteFor(@Param("userId") Long userId, @Param("purpose") EmailToken.Purpose purpose);

    // 만료된 토큰을 지우고 지운 줄 수를 돌려준다
    int deleteExpired(@Param("now") LocalDateTime now);
}
