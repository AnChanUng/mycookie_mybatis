package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.PointAccount;

import java.util.Optional;

@Mapper
public interface PointAccountMapper extends CrudMapper<PointAccount, Long> {

    default Object idOf(PointAccount e) { return e.getUserId(); }
    default boolean assignedId() { return true; }

    // 지급 · 구매는 같은 계정 줄을 잠그고 처리해 두 요청이 겹쳐도 두 번 주거나 잔액이 틀어지지 않게 한다
    Optional<PointAccount> findForUpdate(@Param("userId") Long userId);
}
