package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.csstudy.backend.entity.SocialAccount;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface SocialAccountMapper extends CrudMapper<SocialAccount, Long> {

    default Object idOf(SocialAccount e) { return e.getId(); }

    default void beforeInsert(SocialAccount e) { if (e.getCreatedAt() == null) e.setCreatedAt(LocalDateTime.now()); }

    // 제공자(google 등)와 그쪽 사용자 ID로 연결된 계정 찾기(user 도 같이 채워진다)
    Optional<SocialAccount> findByProviderAndProviderUserId(@Param("provider") String provider, @Param("providerUserId") String providerUserId);

    // 그 계정에 그 제공자가 이미 연결돼 있는지
    boolean existsByUserIdAndProvider(@Param("userId") Long userId, @Param("provider") String provider);

    // 그 계정에 연결된 소셜 계정들
    List<SocialAccount> findByUserId(Long userId);
}
