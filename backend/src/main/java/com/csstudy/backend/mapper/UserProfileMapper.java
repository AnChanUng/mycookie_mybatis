package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.UserProfile;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Mapper
public interface UserProfileMapper extends CrudMapper<UserProfile, Long> {

    default Object idOf(UserProfile e) { return e.getId(); }

    // 그 계정의 프로필 꾸미기
    Optional<UserProfile> findByUserId(Long userId);
    // 여러 계정의 프로필. 목록이 비면 아무것도 돌려주지 않는다
    List<UserProfile> findByUserIdIn(@Param("userIds") Collection<Long> userIds);
}
