package com.yuk1.rtbsys.service;

import java.math.BigDecimal;

public interface BudgetService {
    boolean deduct(Long adId, BigDecimal payPrice, BigDecimal dailyBudget);
}
