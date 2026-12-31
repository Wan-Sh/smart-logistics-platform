package com.logistics.api;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.OrderClaimEntity;
import com.logistics.api.entity.OrderEntity;
import com.logistics.api.mapper.OrderClaimMapper;
import com.logistics.api.mapper.OrderMapper;
import com.logistics.api.service.ClaimService;
import com.logistics.api.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Module 4 Basic-Path Unit Tests: Claim 3-Branch Arbitration (REFUND_ALL / PARTIAL / REJECTED).
 */
class ClaimArbitrationTest {
    private OrderClaimMapper claimMapper;
    private OrderMapper orderMapper;
    private WalletService walletService;
    private ClaimService claimService;

    @BeforeEach
    void setUp() {
        claimMapper = mock(OrderClaimMapper.class);
        orderMapper = mock(OrderMapper.class);
        walletService = mock(WalletService.class);
        claimService = new ClaimService(claimMapper, orderMapper, walletService);
    }

    @Test
    void arbitrateRefundAll() {
        setupPendingClaim(1L, 10L, new BigDecimal("4000"));
        Map<String, Object> res = claimService.arbitrate(1L, "REFUND_ALL", BigDecimal.ZERO, "核实货损全额退");
        assertEquals("CLOSED", res.get("orderState"));
        assertEquals(new BigDecimal("4000"), res.get("shipperPayout"));
        assertEquals(BigDecimal.ZERO, res.get("driverPayout"));
        verify(walletService).credit(eq(2L), eq(10L), eq("CLAIM_PAYOUT"), eq(new BigDecimal("4000")), anyString());
    }

    @Test
    void arbitratePartialSplitsEscrow() {
        setupPendingClaim(2L, 10L, new BigDecimal("4000"));
        Map<String, Object> res = claimService.arbitrate(2L, "PARTIAL", new BigDecimal("1200"), "部分破损赔付1200");
        assertEquals("CLOSED", res.get("orderState"));
        assertEquals(new BigDecimal("1200"), res.get("shipperPayout"));
        assertEquals(new BigDecimal("2800"), res.get("driverPayout"));
        verify(walletService).credit(eq(2L), eq(10L), eq("CLAIM_PAYOUT"), eq(new BigDecimal("1200")), anyString());
        verify(walletService).credit(eq(3L), eq(10L), eq("ESCROW_SETTLE"), eq(new BigDecimal("2800")), anyString());
    }

    @Test
    void arbitrateRejectedSettlesFullToDriver() {
        setupPendingClaim(3L, 10L, new BigDecimal("4000"));
        Map<String, Object> res = claimService.arbitrate(3L, "REJECTED", BigDecimal.ZERO, "签收无损驳回理赔");
        assertEquals("COMPLETED", res.get("orderState"));
        assertEquals(new BigDecimal("4000"), res.get("driverPayout"));
        verify(walletService).credit(eq(3L), eq(10L), eq("ESCROW_SETTLE"), eq(new BigDecimal("4000")), anyString());
    }

    @Test
    void arbitratePartialInvalidAmountRejected() {
        setupPendingClaim(4L, 10L, new BigDecimal("4000"));
        BizException ex = assertThrows(BizException.class,
                () -> claimService.arbitrate(4L, "PARTIAL", new BigDecimal("4000"), "越界金额"));
        assertEquals(400, ex.getStatus());
    }

    @Test
    void serviceRoleCanListAllClaims() {
        org.springframework.jdbc.core.JdbcTemplate jdbc = mock(org.springframework.jdbc.core.JdbcTemplate.class);
        jakarta.servlet.http.HttpServletRequest req = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(req.getAttribute("userId")).thenReturn(6L);
        when(req.getAttribute("role")).thenReturn("SERVICE");
        when(jdbc.queryForList(anyString())).thenReturn(java.util.List.of(Map.of("id", 1L, "order_id", 6L, "status", "PENDING")));

        ClaimController controller = new ClaimController(jdbc, claimService);
        var list = controller.list(req);
        assertEquals(1, list.size());
        verify(jdbc).queryForList(contains("FROM t_order_claim c LEFT JOIN t_order o"));
    }

    private void setupPendingClaim(long claimId, long orderId, BigDecimal escrow) {
        OrderClaimEntity c = new OrderClaimEntity();
        c.setId(claimId); c.setOrderId(orderId); c.setStatus("PENDING");
        OrderEntity o = new OrderEntity();
        o.setId(orderId); o.setOrderNo("SL20260010"); o.setShipperId(2L); o.setDriverId(3L);
        o.setState("CLAIMING"); o.setDealPrice(escrow);
        when(claimMapper.selectById(claimId)).thenReturn(c);
        when(orderMapper.selectById(orderId)).thenReturn(o);
        when(claimMapper.arbitrateAtomic(eq(claimId), anyString(), any(), anyString())).thenReturn(1);
        when(orderMapper.finishClaimAtomic(eq(orderId), anyString(), anyString(), anyString())).thenReturn(1);
    }
}
