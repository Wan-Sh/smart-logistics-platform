package com.logistics.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.api.entity.OrderClaimEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

public interface OrderClaimMapper extends BaseMapper<OrderClaimEntity> {
    @Update("UPDATE t_order_claim SET status=#{status}, payout_amount=#{payout}, admin_opinion=#{opinion}, handled_at=NOW() WHERE id=#{claimId} AND status='PENDING'")
    int arbitrateAtomic(@Param("claimId") long claimId, @Param("status") String status,
                        @Param("payout") BigDecimal payout, @Param("opinion") String opinion);
}
