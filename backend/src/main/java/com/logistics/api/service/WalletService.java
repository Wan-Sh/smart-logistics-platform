package com.logistics.api.service;

import com.logistics.api.common.BizException;
import com.logistics.api.entity.UserEntity;
import com.logistics.api.entity.WalletLogEntity;
import com.logistics.api.mapper.UserMapper;
import com.logistics.api.mapper.WalletLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {
    private final UserMapper userMapper;
    private final WalletLogMapper walletLogMapper;

    public WalletService(UserMapper userMapper, WalletLogMapper walletLogMapper) {
        this.userMapper = userMapper;
        this.walletLogMapper = walletLogMapper;
    }

    @Transactional
    public BigDecimal deduct(long userId, Long orderId, String action, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("扣款金额必须大于 0");
        }
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        BigDecimal before = user.getWalletBalance();
        int rows = userMapper.deductBalance(userId, amount);
        if (rows != 1) {
            throw BizException.conflict("账户余额不足，请先充值后再选定司机托管运费");
        }
        BigDecimal after = before.subtract(amount);
        recordLog(userId, orderId, action, amount.negate(), before, after, remark);
        return after;
    }

    @Transactional
    public BigDecimal credit(long userId, Long orderId, String action, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw BizException.badRequest("入账金额必须大于 0");
        }
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw BizException.notFound("用户不存在");
        }
        BigDecimal before = user.getWalletBalance();
        int rows = userMapper.addBalance(userId, amount);
        if (rows != 1) {
            throw BizException.conflict("资金入账失败");
        }
        BigDecimal after = before.add(amount);
        recordLog(userId, orderId, action, amount, before, after, remark);
        return after;
    }

    private void recordLog(long userId, Long orderId, String action, BigDecimal amount,
                           BigDecimal before, BigDecimal after, String remark) {
        WalletLogEntity log = new WalletLogEntity();
        log.setUserId(userId);
        log.setOrderId(orderId);
        log.setAction(action);
        log.setAmount(amount);
        log.setBalanceBefore(before);
        log.setBalanceAfter(after);
        log.setRemark(remark);
        walletLogMapper.insert(log);
    }
}
