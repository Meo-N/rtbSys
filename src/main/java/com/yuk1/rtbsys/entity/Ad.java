package com.yuk1.rtbsys.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 广告实体，对应 {@code ad} 表（广告主投放的创意、出价、日预算及投放状态）。
 */
@Data
public class Ad {
    /** 自增主键（广告 ID） */
    private Long id;

    /** 广告主 ID */
    private Integer advertiserId;

    /** 创意标题 */
    private String title;

    /** 创意素材图片 URL */
    private String creativeUrl;

    /** 行业类目，Zipf 分布 */
    private String categoryCode;

    /** 出价，单位元。对数正态长尾 */
    private BigDecimal bid;

    /** 日预算，离散档位（单位：元） */
    private BigDecimal dailyBudget;

    /** 1 在投 / 2 暂停 / 3 已耗尽 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 最后修改时间 */
    private LocalDateTime updatedAt;
}
