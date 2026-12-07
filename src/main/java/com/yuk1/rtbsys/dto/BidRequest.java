package com.yuk1.rtbsys.dto;

import lombok.Data;

/**
 * {@code /bid} 实时竞价请求参数（携带用户实时画像，用于多维定向召回）。
 * 任一字段为空时表示该维度不限。
 */
@Data
public class BidRequest {
    /** 地域编码（如 {@code 110000} 代表北京），对应 {@code ad_target.dim_type=1} */
    private String region;

    /** 年龄段分桶（如 {@code 25-30}），对应 {@code ad_target.dim_type=2} */
    private String ageBracket;

    /** 性别码：1 男 / 2 女 / 0 未知，对应 {@code ad_target.dim_type=3} */
    private Integer gender;

    /** 兴趣标签（如 {@code 数码科技}），对应 {@code ad_target.dim_type=4} */
    private String interests;
}
