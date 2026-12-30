package com.logistics.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.logistics.api.entity.UserEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

public interface UserMapper extends BaseMapper<UserEntity> {
    @Update("UPDATE t_user SET wallet_balance = wallet_balance - #{amount} WHERE id = #{userId} AND wallet_balance >= #{amount}")
    int deductBalance(@Param("userId") long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE t_user SET wallet_balance = wallet_balance + #{amount} WHERE id = #{userId}")
    int addBalance(@Param("userId") long userId, @Param("amount") BigDecimal amount);

    @Update("UPDATE t_user SET credit_score = GREATEST(0, credit_score - #{delta}) WHERE id = #{userId}")
    int deductCredit(@Param("userId") long userId, @Param("delta") BigDecimal delta);
}
