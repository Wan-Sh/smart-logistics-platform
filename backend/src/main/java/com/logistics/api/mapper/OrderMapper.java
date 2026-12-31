package com.logistics.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.api.entity.OrderEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

public interface OrderMapper extends BaseMapper<OrderEntity> {

    @Update("UPDATE t_order SET state='SELECTED', driver_id=#{driverId}, deal_price=#{dealPrice}, escrow_state='FROZEN', remark=#{remark} WHERE id=#{orderId} AND state='WAITING'")
    int selectDriverAtomic(@Param("orderId") long orderId, @Param("driverId") long driverId,
                           @Param("dealPrice") BigDecimal dealPrice, @Param("remark") String remark);

    @Update("UPDATE t_order SET state=#{newState}, remark=#{remark} WHERE id=#{orderId} AND state=#{oldState}")
    int transitionStateAtomic(@Param("orderId") long orderId, @Param("oldState") String oldState,
                              @Param("newState") String newState, @Param("remark") String remark);

    @Update("UPDATE t_order SET state='COMPLETED', escrow_state='SETTLED', remark=#{remark} WHERE id=#{orderId} AND state='ARRIVED'")
    int confirmAndSettleAtomic(@Param("orderId") long orderId, @Param("remark") String remark);

    @Update("UPDATE t_order SET state='CANCELLED', escrow_state=#{escrowState}, remark=#{remark} WHERE id=#{orderId} AND state=#{oldState}")
    int cancelAtomic(@Param("orderId") long orderId, @Param("oldState") String oldState,
                     @Param("escrowState") String escrowState, @Param("remark") String remark);

    @Update("UPDATE t_order SET state='WAITING', driver_id=NULL, deal_price=0, escrow_state='REFUNDED', remark=#{remark} WHERE id=#{orderId} AND state='SELECTED'")
    int resetOnBreachAtomic(@Param("orderId") long orderId, @Param("remark") String remark);

    @Update("UPDATE t_order SET state=#{finalState}, escrow_state=#{escrowState}, remark=#{remark} WHERE id=#{orderId} AND state='CLAIMING'")
    int finishClaimAtomic(@Param("orderId") long orderId, @Param("finalState") String finalState,
                          @Param("escrowState") String escrowState, @Param("remark") String remark);
}
