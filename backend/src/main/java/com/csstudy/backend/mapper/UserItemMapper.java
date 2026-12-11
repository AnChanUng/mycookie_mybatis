package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.UserItem;

import java.util.List;

@Mapper
public interface UserItemMapper extends CrudMapper<UserItem, Long> {

    default Object idOf(UserItem e) { return e.getId(); }

    // 그 계정이 산 아이템들
    List<UserItem> findByUserId(Long userId);
    // 그 아이템을 이미 샀는지
    boolean existsByUserIdAndItemKey(@Param("userId") Long userId, @Param("itemKey") String itemKey);
}
