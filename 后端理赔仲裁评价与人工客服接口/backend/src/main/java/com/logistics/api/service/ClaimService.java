package com.logistics.api.service;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.OrderClaimEntity;
import com.logistics.api.entity.OrderEntity;
import com.logistics.api.mapper.OrderClaimMapper;
import com.logistics.api.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Module 4 (Basic Path): Cargo Damage Claim & 3-Branch Admin Arbitration (REFUND_ALL / PARTIAL / REJECTED).
 */
@Service
public class ClaimService {
    private final OrderClaimMapper claimMapper;
    private final OrderMapper orderMapper;
    private final WalletService walletService;

    public ClaimService(OrderClaimMapper claimMapper, OrderMapper orderMapper, WalletService walletService) {
        this.claimMapper = claimMapper;
        this.orderMapper = orderMapper;
        this.walletService = walletService;
    }

    @Transactional
    public OrderClaimEntity submitClaim(long orderId, long applicantId, String role,
                                        String claimType, BigDecimal amount, String evidence) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && !order.getShipperId().equals(applicantId)) {
            throw BizException.forbidden("仅本单货主可发起货损或延误理赔申请");
        }
        String st = order.getState();
        if (!"IN_TRANSIT".equals(st) && !"ARRIVED".equals(st)) {
            throw BizException.conflict("仅「运输中」或「已到达」状态的运单可申请理赔");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("索赔金额必须大于 0");
        }
        if (order.getDealPrice() != null && amount.compareTo(order.getDealPrice()) > 0) {
            throw BizException.badRequest("索赔金额不能超过托管成交运费：" + order.getDealPrice());
        }
        if (orderMapper.transitionStateAtomic(orderId, st, "CLAIMING", "货主发起理赔申诉，托管运费已冻结待仲裁") != 1) {
            throw BizException.conflict("运单状态已变化，理赔提交失败");
        }
        OrderClaimEntity claim = new OrderClaimEntity();
        claim.setOrderId(orderId);
        claim.setApplicantId(applicantId);
        claim.setClaimType(claimType != null && !claimType.isBlank() ? claimType : "DAMAGE");
        claim.setAmount(amount);
        claim.setEvidence(evidence != null ? evidence : "");
        claim.setStatus("PENDING");
        claim.setPayoutAmount(BigDecimal.ZERO);
        claim.setAdminOpinion("");
        claimMapper.insert(claim);
        return claim;
    }

    /**
     * Admin 3-branch arbitration:
     *   - REFUND_ALL: full escrow refunded to shipper, order -> CLOSED
     *   - PARTIAL: payoutAmount to shipper, remainder (dealPrice - payoutAmount) to driver, order -> CLOSED
     *   - REJECTED: full escrow settled to driver, order -> COMPLETED
     */
    @Transactional
    public Map<String, Object> arbitrate(long claimId, String decision, BigDecimal payoutAmount, String opinion) {
        OrderClaimEntity claim = claimMapper.selectById(claimId);
        if (claim == null) throw BizException.notFound("理赔单不存在");
        if (!"PENDING".equals(claim.getStatus())) {
            throw BizException.conflict("该理赔单已仲裁完成，禁止重复处理");
        }
        OrderEntity order = orderMapper.selectById(claim.getOrderId());
        if (order == null || !"CLAIMING".equals(order.getState())) {
            throw BizException.conflict("关联运单当前不处于「理赔中」状态");
        }
        BigDecimal escrow = order.getDealPrice() != null ? order.getDealPrice() : BigDecimal.ZERO;
        String dec = decision != null ? decision.trim().toUpperCase() : "";
        String note = opinion != null ? opinion : "";
        BigDecimal shipperPayout;
        BigDecimal driverPayout;
        String finalOrderState;
        String finalEscrowState;

        switch (dec) {
            case "REFUND_ALL" -> {
                shipperPayout = escrow;
                driverPayout = BigDecimal.ZERO;
                finalOrderState = "CLOSED";
                finalEscrowState = "REFUNDED";
            }
            case "PARTIAL" -> {
                if (payoutAmount == null || payoutAmount.compareTo(BigDecimal.ZERO) <= 0
                        || payoutAmount.compareTo(escrow) >= 0) {
                    throw BizException.badRequest("部分赔付金额必须大于 0 且小于托管运费 " + escrow);
                }
                shipperPayout = payoutAmount;
                driverPayout = escrow.subtract(payoutAmount);
                finalOrderState = "CLOSED";
                finalEscrowState = "SETTLED";
            }
            case "REJECTED" -> {
                shipperPayout = BigDecimal.ZERO;
                driverPayout = escrow;
                finalOrderState = "COMPLETED";
                finalEscrowState = "SETTLED";
            }
            default -> throw BizException.badRequest("无效的仲裁方案");
        }

        String decLabel = switch (dec) {
            case "REFUND_ALL" -> "全额退款";
            case "PARTIAL" -> "部分赔付";
            case "REJECTED" -> "驳回理赔";
            default -> dec;
        };

        if (claimMapper.arbitrateAtomic(claimId, dec, shipperPayout, note) != 1) {
            throw BizException.conflict("仲裁并发冲突，请刷新重试");
        }
        if (orderMapper.finishClaimAtomic(order.getId(), finalOrderState, finalEscrowState,
                "理赔仲裁完成（" + decLabel + "）：" + note) != 1) {
            throw BizException.conflict("运单仲裁状态回写失败");
        }
        if (shipperPayout.compareTo(BigDecimal.ZERO) > 0) {
            walletService.credit(order.getShipperId(), order.getId(), "CLAIM_PAYOUT", shipperPayout,
                    "理赔仲裁赔付（" + decLabel + "）：" + order.getOrderNo());
        }
        if (driverPayout.compareTo(BigDecimal.ZERO) > 0 && order.getDriverId() != null) {
            walletService.credit(order.getDriverId(), order.getId(), "ESCROW_SETTLE", driverPayout,
                    "理赔仲裁余款结算（" + decLabel + "）：" + order.getOrderNo());
        }
        return Map.of(
                "success", true,
                "claimId", claimId,
                "decision", dec,
                "shipperPayout", shipperPayout,
                "driverPayout", driverPayout,
                "orderState", finalOrderState
        );
    }
}
