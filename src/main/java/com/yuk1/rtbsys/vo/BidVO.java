package com.yuk1.rtbsys.vo;

import com.yuk1.rtbsys.entity.Ad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BidVO {
    /** 胜出广告 */
    private Ad winner;

    /** 本次二价实际扣费（元） */
    private BigDecimal payPrice;

    /** 扣费后今日剩余预算（元） */
    private BigDecimal remainBudget;
}
