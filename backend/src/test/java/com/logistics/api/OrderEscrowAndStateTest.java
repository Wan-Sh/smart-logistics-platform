package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.OrderBidEntity;
import com.logistics.api.entity.OrderEntity;
import com.logistics.api.mapper.OrderBidMapper;
import com.logistics.api.mapper.OrderMapper;
import com.logistics.api.mapper.UserMapper;
import com.logistics.api.service.OrderService;
import com.logistics.api.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Module 2 & 3 Basic-Path Unit Tests:
 * - Select Driver + Escrow Freeze (ownership, state, concurrent conflict, success)
 * - Confirm Receipt Settlement + Cancel Refund + Driver Breach Credit Penalty
 */
class OrderEscrowAndStateTest {
    private OrderMapper orderMapper;
    private OrderBidMapper bidMapper;
    private UserMapper userMapper;
    private WalletService walletService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        bidMapper = mock(OrderBidMapper.class);
        userMapper = mock(UserMapper.class);
        walletService = mock(WalletService.class);
        orderService = new OrderService(orderMapper, bidMapper, userMapper, walletService, mock(JdbcTemplate.class));
    }

    @Test
    void selectBidSuccessAndEscrowFrozen() {
        OrderEntity o = sampleOrder(1L, 2L, null, "WAITING", "UNPAID", new BigDecimal("3800"));
        OrderBidEntity b = new OrderBidEntity();
        b.setId(10L); b.setOrderId(1L); b.setDriverId(3L); b.setBidPrice(new BigDecimal("3700")); b.setStatus("PENDING");

        when(orderMapper.selectById(1L)).thenReturn(o);
        when(bidMapper.selectById(10L)).thenReturn(b);
        when(orderMapper.selectDriverAtomic(eq(1L), eq(3L), eq(new BigDecimal("3700")), anyString())).thenReturn(1);
        when(walletService.deduct(eq(2L), eq(1L), eq("ESCROW_FREEZE"), eq(new BigDecimal("3700")), anyString()))
                .thenReturn(new BigDecimal("46300"));

        Map<String, Object> res = orderService.selectBid(1L, 10L, 2L, "SHIPPER");
        assertEquals(true, res.get("success"));
        assertEquals("FROZEN", res.get("escrowState"));
        verify(bidMapper).markSelected(10L, 1L);
        verify(bidMapper).rejectOthers(1L, 10L);
    }

    @Test
    void selectBidRejectsWrongShipperAndConcurrentUpdate() {
        OrderEntity o = sampleOrder(1L, 2L, null, "WAITING", "UNPAID", new BigDecimal("3800"));
        when(orderMapper.selectById(1L)).thenReturn(o);

        BizException ex403 = assertThrows(BizException.class, () -> orderService.selectBid(1L, 10L, 99L, "SHIPPER"));
        assertEquals(403, ex403.getStatus());

        OrderBidEntity b = new OrderBidEntity();
        b.setId(10L); b.setOrderId(1L); b.setDriverId(3L); b.setBidPrice(new BigDecimal("3700")); b.setStatus("PENDING");
        when(bidMapper.selectById(10L)).thenReturn(b);
        when(orderMapper.selectDriverAtomic(anyLong(), anyLong(), any(), anyString())).thenReturn(0);

        BizException ex409 = assertThrows(BizException.class, () -> orderService.selectBid(1L, 10L, 2L, "SHIPPER"));
        assertEquals(409, ex409.getStatus());
    }

    @Test
    void confirmReceiptSettlesDriverOnce() {
        OrderEntity o = sampleOrder(1L, 2L, 3L, "ARRIVED", "FROZEN", new BigDecimal("3700"));
        when(orderMapper.selectById(1L)).thenReturn(o);
        when(orderMapper.confirmAndSettleAtomic(eq(1L), anyString())).thenReturn(1);
        when(walletService.credit(eq(3L), eq(1L), eq("ESCROW_SETTLE"), eq(new BigDecimal("3700")), anyString()))
                .thenReturn(new BigDecimal("16200"));

        Map<String, Object> res = orderService.confirmReceipt(1L, 2L, "SHIPPER");
        assertEquals("COMPLETED", res.get("state"));
        assertEquals("SETTLED", res.get("escrowState"));
    }

    @Test
    void breachRefundsShipperAndDeductsDriverCredit() {
        OrderEntity o = sampleOrder(1L, 2L, 3L, "SELECTED", "FROZEN", new BigDecimal("3700"));
        when(orderMapper.selectById(1L)).thenReturn(o);
        when(orderMapper.resetOnBreachAtomic(eq(1L), anyString())).thenReturn(1);

        Map<String, Object> res = orderService.reportDriverBreach(1L, 2L, "SHIPPER", "超时未装货");
        assertEquals("WAITING", res.get("state"));
        verify(walletService).credit(eq(2L), eq(1L), eq("BREACH_REFUND"), eq(new BigDecimal("3700")), anyString());
        verify(userMapper).deductCredit(3L, BigDecimal.TEN);
    }

    @Test
    void createOrderAcceptsSmallDecimalWeightAndVolume() {
        OrderEntity o = new OrderEntity();
        o.setOriginCity("上海");
        o.setDestinationCity("杭州");
        o.setCargoName("精密测试仪");
        o.setCargoType("电子产品");
        o.setWeight(new BigDecimal("0.050"));
        o.setVolume(new BigDecimal("0.025"));
        o.setEstimatedPrice(new BigDecimal("800"));

        OrderEntity saved = orderService.createOrder(2L, "SHIPPER", o);
        assertEquals("WAITING", saved.getState());
        assertEquals(new BigDecimal("0.050"), saved.getWeight());
        assertEquals(new BigDecimal("0.025"), saved.getVolume());
        verify(orderMapper).insert(any(OrderEntity.class));
    }

    @Test
    void createOrderRejectsSameOriginAndDestination() {
        OrderEntity o = new OrderEntity();
        o.setOriginCity("上海");
        o.setDestinationCity("上海");
        o.setWeight(new BigDecimal("2.000"));
        o.setVolume(new BigDecimal("6.000"));
        o.setEstimatedPrice(new BigDecimal("1200"));

        BizException ex = assertThrows(BizException.class, () -> orderService.createOrder(2L, "SHIPPER", o));
        assertEquals(400, ex.getStatus());
        verify(orderMapper, never()).insert(any(OrderEntity.class));
    }

    @Test
    void createOrderRejectsNonPositiveMetrics() {
        OrderEntity o = new OrderEntity();
        o.setOriginCity("上海");
        o.setDestinationCity("北京");
        o.setWeight(BigDecimal.ZERO);
        o.setVolume(new BigDecimal("5.000"));
        o.setEstimatedPrice(new BigDecimal("1500"));

        BizException exW = assertThrows(BizException.class, () -> orderService.createOrder(2L, "SHIPPER", o));
        assertEquals(400, exW.getStatus());

        o.setWeight(new BigDecimal("1.500"));
        o.setVolume(new BigDecimal("-1.000"));
        BizException exV = assertThrows(BizException.class, () -> orderService.createOrder(2L, "SHIPPER", o));
        assertEquals(400, exV.getStatus());

        o.setVolume(new BigDecimal("5.000"));
        o.setEstimatedPrice(BigDecimal.ZERO);
        BizException exP = assertThrows(BizException.class, () -> orderService.createOrder(2L, "SHIPPER", o));
        assertEquals(400, exP.getStatus());
    }

    private OrderEntity sampleOrder(long id, long shipperId, Long driverId, String state, String escrow, BigDecimal deal) {
        OrderEntity o = new OrderEntity();
        o.setId(id); o.setOrderNo("SL20260001"); o.setShipperId(shipperId); o.setDriverId(driverId);
        o.setState(state); o.setEscrowState(escrow); o.setDealPrice(deal); o.setEstimatedPrice(deal);
        return o;
    }
}
