package com.logistics.api.service;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.OrderBidEntity;
import com.logistics.api.entity.OrderEntity;
import com.logistics.api.mapper.OrderBidMapper;
import com.logistics.api.mapper.OrderMapper;
import com.logistics.api.mapper.UserMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {
    private static final BigDecimal BREACH_CREDIT_PENALTY = BigDecimal.TEN;

    private final OrderMapper orderMapper;
    private final OrderBidMapper bidMapper;
    private final UserMapper userMapper;
    private final WalletService walletService;
    private final JdbcTemplate jdbc;

    public OrderService(OrderMapper orderMapper, OrderBidMapper bidMapper, UserMapper userMapper,
                        WalletService walletService, JdbcTemplate jdbc) {
        this.orderMapper = orderMapper;
        this.bidMapper = bidMapper;
        this.userMapper = userMapper;
        this.walletService = walletService;
        this.jdbc = jdbc;
    }

    @Transactional
    public OrderEntity createOrder(long shipperId, String role, OrderEntity order) {
        if (!"SHIPPER".equals(role) && !"ADMIN".equals(role)) {
            throw BizException.forbidden("仅货主或管理员可发布货源");
        }
        if (order.getOriginCity() == null || order.getOriginCity().isBlank()
                || order.getDestinationCity() == null || order.getDestinationCity().isBlank()) {
            throw BizException.badRequest("出发城市与目的城市不能为空");
        }
        if (order.getOriginCity().trim().equals(order.getDestinationCity().trim())) {
            throw BizException.badRequest("出发城市与目的城市不能相同");
        }
        if (order.getWeight() != null && order.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("货物重量必须大于 0");
        }
        if (order.getVolume() != null && order.getVolume().compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("货物体积必须大于 0");
        }
        if (order.getEstimatedPrice() != null && order.getEstimatedPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("期望运费必须大于 0");
        }
        String no = "SL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(10, 99);
        order.setOrderNo(no);
        order.setShipperId(shipperId);
        order.setState("WAITING");
        order.setEscrowState("UNPAID");
        order.setDealPrice(BigDecimal.ZERO);
        if (order.getCargoName() == null || order.getCargoName().isBlank()) order.setCargoName("标准货物");
        if (order.getCargoType() == null || order.getCargoType().isBlank()) order.setCargoType("普货");
        if (order.getRemark() == null) order.setRemark("货主发布货源，等待司机报价");
        orderMapper.insert(order);
        return order;
    }

    @Transactional
    public OrderBidEntity placeBid(long orderId, long driverId, String role, BigDecimal bidPrice, String note) {
        if (!"DRIVER".equals(role) && !"ADMIN".equals(role)) {
            throw BizException.forbidden("仅司机角色可参与竞价报名");
        }
        if (bidPrice == null || bidPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("报价金额必须大于 0");
        }
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"WAITING".equals(order.getState())) {
            throw BizException.conflict("该货源当前状态不可报名");
        }
        OrderBidEntity bid = new OrderBidEntity();
        bid.setOrderId(orderId);
        bid.setDriverId(driverId);
        bid.setBidPrice(bidPrice);
        bid.setNote(note != null ? note : "司机主动报价承运");
        bid.setAiScore(BigDecimal.ZERO);
        bid.setReason("");
        bid.setStatus("PENDING");
        bidMapper.insert(bid);
        return bid;
    }

    /**
     * Module 2 (Basic Path): Shipper selects a winning driver bid and freezes freight in escrow.
     */
    @Transactional
    public Map<String, Object> selectBid(long orderId, long bidId, long operatorId, String role) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && !order.getShipperId().equals(operatorId)) {
            throw BizException.forbidden("只能对本人发布的货源选定司机");
        }
        if (!"WAITING".equals(order.getState())) {
            throw BizException.conflict("运单当前状态不允许选定司机");
        }
        OrderBidEntity bid = bidMapper.selectById(bidId);
        if (bid == null || !bid.getOrderId().equals(orderId) || !"PENDING".equals(bid.getStatus())) {
            throw BizException.conflict("所选竞价记录无效或已被处理");
        }
        // Atomic conditional UPDATE guards against concurrent double-selection
        int updated = orderMapper.selectDriverAtomic(
                orderId, bid.getDriverId(), bid.getBidPrice(), "货主已选定承运司机，运费进入平台托管");
        if (updated != 1) {
            throw BizException.conflict("运单已被其他操作处理，请刷新后重试");
        }
        bidMapper.markSelected(bidId, orderId);
        bidMapper.rejectOthers(orderId, bidId);
        BigDecimal balanceAfter = walletService.deduct(
                order.getShipperId(), orderId, "ESCROW_FREEZE", bid.getBidPrice(),
                "选定司机托管运费：" + order.getOrderNo());
        return Map.of(
                "success", true,
                "orderId", orderId,
                "driverId", bid.getDriverId(),
                "dealPrice", bid.getBidPrice(),
                "escrowState", "FROZEN",
                "shipperBalanceAfter", balanceAfter
        );
    }

    /**
     * Module 3 (Basic Path): Driver starts transport (SELECTED -> IN_TRANSIT).
     */
    @Transactional
    public Map<String, Object> startTransport(long orderId, long operatorId, String role) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && (order.getDriverId() == null || !order.getDriverId().equals(operatorId))) {
            throw BizException.forbidden("仅中标承运司机可执行发车操作");
        }
        if (!"SELECTED".equals(order.getState())) {
            throw BizException.conflict("仅「待发车」状态的运单可以发车");
        }
        if (orderMapper.transitionStateAtomic(orderId, "SELECTED", "IN_TRANSIT", "司机已装车发车，正在运输") != 1) {
            throw BizException.conflict("发车状态更新冲突，请刷新重试");
        }
        return Map.of("success", true, "orderId", orderId, "state", "IN_TRANSIT");
    }

    /**
     * Module 3 (Basic Path): Driver marks arrival (IN_TRANSIT -> ARRIVED).
     */
    @Transactional
    public Map<String, Object> arriveOrder(long orderId, long operatorId, String role) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && (order.getDriverId() == null || !order.getDriverId().equals(operatorId))) {
            throw BizException.forbidden("仅中标承运司机可确认到达");
        }
        if (!"IN_TRANSIT".equals(order.getState())) {
            throw BizException.conflict("仅「运输中」状态的运单可标记到达");
        }
        if (orderMapper.transitionStateAtomic(orderId, "IN_TRANSIT", "ARRIVED", "司机已到达目的地，待货主确认收货") != 1) {
            throw BizException.conflict("到达状态更新冲突，请刷新重试");
        }
        return Map.of("success", true, "orderId", orderId, "state", "ARRIVED");
    }

    /**
     * Module 3 (Basic Path): Shipper confirms receipt -> settles escrow to driver atomically.
     */
    @Transactional
    public Map<String, Object> confirmReceipt(long orderId, long operatorId, String role) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && !order.getShipperId().equals(operatorId)) {
            throw BizException.forbidden("仅本单货主可确认收货并结算运费");
        }
        if (!"ARRIVED".equals(order.getState())) {
            throw BizException.conflict("仅「已到达」状态的运单可确认收货");
        }
        if (orderMapper.confirmAndSettleAtomic(orderId, "货主确认收货，平台托管运费已结算至司机账户") != 1) {
            throw BizException.conflict("该运单已结算或状态变更，禁止重复结算");
        }
        BigDecimal settled = order.getDealPrice() != null && order.getDealPrice().compareTo(BigDecimal.ZERO) > 0
                ? order.getDealPrice()
                : order.getEstimatedPrice();
        BigDecimal driverBalanceAfter = walletService.credit(
                order.getDriverId(), orderId, "ESCROW_SETTLE", settled,
                "运单完成结算运费：" + order.getOrderNo());
        return Map.of(
                "success", true,
                "orderId", orderId,
                "state", "COMPLETED",
                "escrowState", "SETTLED",
                "settledAmount", settled,
                "driverBalanceAfter", driverBalanceAfter
        );
    }

    /**
     * Abnormal Flow 1: Shipper cancels order (WAITING -> free cancel; SELECTED -> refund escrow).
     */
    @Transactional
    public Map<String, Object> cancelOrder(long orderId, long operatorId, String role, String reason) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && !order.getShipperId().equals(operatorId)) {
            throw BizException.forbidden("仅本单货主或管理员可取消运单");
        }
        String st = order.getState();
        if (!"WAITING".equals(st) && !"SELECTED".equals(st)) {
            throw BizException.conflict("已发车或已完结运单不可直接取消");
        }
        boolean needRefund = "SELECTED".equals(st) && "FROZEN".equals(order.getEscrowState())
                && order.getDealPrice() != null && order.getDealPrice().compareTo(BigDecimal.ZERO) > 0;
        String newEscrow = needRefund ? "REFUNDED" : order.getEscrowState();
        String note = (reason != null && !reason.isBlank()) ? "货主取消：" + reason : "货主取消运单";
        if (orderMapper.cancelAtomic(orderId, st, newEscrow, note) != 1) {
            throw BizException.conflict("取消失败，运单状态已发生变化");
        }
        BigDecimal refunded = BigDecimal.ZERO;
        if (needRefund) {
            refunded = order.getDealPrice();
            walletService.credit(order.getShipperId(), orderId, "CANCEL_REFUND", refunded,
                    "未发车取消退还托管运费：" + order.getOrderNo());
        }
        return Map.of("success", true, "orderId", orderId, "state", "CANCELLED", "refundedAmount", refunded);
    }

    /**
     * Abnormal Flow 2: Driver breach (爽约) -> refund shipper, reopen cargo to WAITING, deduct driver credit -10.
     */
    @Transactional
    public Map<String, Object> reportDriverBreach(long orderId, long operatorId, String role, String reason) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw BizException.notFound("运单不存在");
        if (!"ADMIN".equals(role) && !order.getShipperId().equals(operatorId)) {
            throw BizException.forbidden("仅本单货主或管理员可确认司机爽约");
        }
        if (!"SELECTED".equals(order.getState()) || order.getDriverId() == null) {
            throw BizException.conflict("仅「待发车」状态的运单可判定司机爽约");
        }
        Long breachingDriverId = order.getDriverId();
        BigDecimal refundAmt = order.getDealPrice();
        String note = "司机爽约释放货源" + (reason != null && !reason.isBlank() ? "：" + reason : "");
        if (orderMapper.resetOnBreachAtomic(orderId, note) != 1) {
            throw BizException.conflict("爽约处理冲突，请刷新重试");
        }
        bidMapper.rejectSelectedOnBreach(orderId);
        if (refundAmt != null && refundAmt.compareTo(BigDecimal.ZERO) > 0) {
            walletService.credit(order.getShipperId(), orderId, "BREACH_REFUND", refundAmt,
                    "司机爽约退还托管运费：" + order.getOrderNo());
        }
        userMapper.deductCredit(breachingDriverId, BREACH_CREDIT_PENALTY);
        return Map.of(
                "success", true,
                "orderId", orderId,
                "state", "WAITING",
                "breachingDriverId", breachingDriverId,
                "creditDeducted", BREACH_CREDIT_PENALTY,
                "refundedAmount", refundAmt != null ? refundAmt : BigDecimal.ZERO
        );
    }

    /**
     * Abnormal Flow 3: Invoke MySQL stored procedure sp_close_timeout_orders().
     */
    public Map<String, Object> closeTimeoutOrders() {
        Integer closed = jdbc.queryForObject("CALL sp_close_timeout_orders()", Integer.class);
        return Map.of("success", true, "closedCount", closed != null ? closed : 0);
    }
}
