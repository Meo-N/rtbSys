package com.yuk1.rtbsys.vo;

import com.yuk1.rtbsys.entity.Ad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 单次竞价胜出结果视图；当无可用候选或全部预算不足时，接口返回 {@code data = null}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BidVO {
    /** 胜出广告 */
    private Ad winner;

    /** 本次二价实际扣费（元） */
    private BigDecimal payPrice;
}
