package com.csstudy.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.csstudy.backend.entity.TierPurchase;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TierPurchaseMapper extends CrudMapper<TierPurchase, Long> {

    default Object idOf(TierPurchase e) { return e.getId(); }

    // 같은 주문을 두 번 승인하지 않도록 잠그고 읽는다
    Optional<TierPurchase> findByOrderIdForUpdate(@Param("orderId") String orderId);

    // 한 계정의 주문 가운데 주어진 상태인 것을 최근 것부터
    List<TierPurchase> findByUserIdAndStatusOrderByIdDesc(@Param("userId") Long userId, @Param("status") TierPurchase.Status status);
}
