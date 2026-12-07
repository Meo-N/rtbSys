package com.yuk1.rtbsys.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 竞价曝光日志实体，对应 {@code bid_log} 表（第 3 关版本 A 精简表结构）。
 *
 * <p>用于记录每次 {@code /bid} 的结构化排查流水（区别于 SLF4J 运行日志，也不承载不可丢的资金对账职责）。
 */
@Data
@TableName("bid_log")
public class BidLog {

    /** 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 竞价请求唯一 ID（固定 32 位去横杠 UUID，对应表字段 CHAR(32)） */
    private String requestId;

    /** 胜出广告 ID；{@code hasAd = 0}（空广告）时为 {@code null} */
    private Long adId;

    /** 是否命中广告：1 有广告 / 0 空广告 */
    private Integer hasAd;

    /** 胜出广告原出价（元）；空广告时为 {@code null} */
    private BigDecimal winBid;

    /** 二价实际扣费（元）；空广告时为 {@code null} */
    private BigDecimal payPrice;

    /** 本次竞价请求端到端总耗时（毫秒） */
    private Integer costMs;

    /** 竞价发生时间（精确到毫秒，对应 DATETIME(3)） */
    private LocalDateTime bidAt;
}
