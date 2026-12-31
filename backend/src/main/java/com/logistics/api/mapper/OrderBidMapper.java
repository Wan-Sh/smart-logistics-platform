package com.logistics.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.api.entity.OrderBidEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface OrderBidMapper extends BaseMapper<OrderBidEntity> {
    @Update("UPDATE t_order_bid SET status='SELECTED' WHERE id=#{bidId} AND order_id=#{orderId} AND status='PENDING'")
    int markSelected(@Param("bidId") long bidId, @Param("orderId") long orderId);

    @Update("UPDATE t_order_bid SET status='REJECTED' WHERE order_id=#{orderId} AND id<>#{bidId} AND status='PENDING'")
    int rejectOthers(@Param("orderId") long orderId, @Param("bidId") long bidId);

    @Update("UPDATE t_order_bid SET status='REJECTED' WHERE order_id=#{orderId} AND status='SELECTED'")
    int rejectSelectedOnBreach(@Param("orderId") long orderId);
}
