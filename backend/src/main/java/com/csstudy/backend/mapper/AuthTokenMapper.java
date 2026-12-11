package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.csstudy.backend.entity.AuthToken;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface AuthTokenMapper extends CrudMapper<AuthToken, Long> {

    default Object idOf(AuthToken e) { return e.getId(); }

    default void beforeInsert(AuthToken e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }

    // 토큰 해시로 로그인 기록 찾기(user 도 같이 채워진다)
    Optional<AuthToken> findByTokenHash(String tokenHash);

    // 로그아웃: 그 토큰 하나를 지운다
    void deleteByTokenHash(String tokenHash);

    // 그 계정의 모든 기기 로그인을 끊는다
    void deleteAllForUser(@Param("userId") Long userId);
}
