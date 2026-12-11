package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.AccountRole;

import java.util.List;
import java.util.Optional;

@Mapper
public interface AccountRoleMapper extends CrudMapper<AccountRole, Long> {

    default Object idOf(AccountRole e) { return e.getId(); }

    // 그 계정이 가진 권한들
    List<AccountRole> findByUserId(Long userId);
    // 그 계정의 그 권한 한 줄
    Optional<AccountRole> findByUserIdAndRole(@Param("userId") Long userId, @Param("role") AccountRole.Role role);
    // 그 계정에 그 권한이 있는지
    boolean existsByUserIdAndRole(@Param("userId") Long userId, @Param("role") AccountRole.Role role);
}
