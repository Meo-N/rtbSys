package com.yuk1.rtbsys.service;

import java.math.BigDecimal;

/**
 * 广告日预算实时管控服务接口。
 */
public interface BudgetService {

    /**
     * 原子校验并扣减指定广告的当日剩余预算。
     *
     * @param adId        广告 ID
     * @param payPrice    本次待扣减金额（单位：元）
     * @param dailyBudget 该广告的日预算上限（单位：元，Redis 桶首次初始化时用于播种）
     * @return {@code true} 表示余额充足且扣减成功；{@code false} 表示当日预算不足
     */
    boolean deduct(Long adId, BigDecimal payPrice, BigDecimal dailyBudget);
}
