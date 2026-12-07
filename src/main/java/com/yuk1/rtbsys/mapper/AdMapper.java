package com.yuk1.rtbsys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuk1.rtbsys.entity.Ad;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 广告主表 {@code ad} 与定向倒排表 {@code ad_target} 的数据访问接口。
 */
@Mapper
public interface AdMapper extends BaseMapper<Ad> {

    /**
     * 按多维定向倒排求交检索在投候选广告（仅 {@code status = 1}），并按出价降序排列。
     * 任一参数为空或空串时，表示忽略该定向维度。
     *
     * @param region     地域编码（{@code dim_type = 1}）
     * @param ageBracket 年龄段分桶（{@code dim_type = 2}）
     * @param gender     标准化性别值（{@code male} / {@code female} / {@code unknown}，{@code dim_type = 3}）
     * @param interests  兴趣标签（{@code dim_type = 4}）
     * @return 符合全部非空定向条件的在投广告列表，按 {@code bid DESC} 排序
     */
    List<Ad> findCandidates(@Param("region") String region,
                            @Param("ageBracket") String ageBracket,
                            @Param("gender") String gender,
                            @Param("interests") String interests);
}
