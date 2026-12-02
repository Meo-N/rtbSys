package com.yuk1.rtbsys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuk1.rtbsys.entity.AdTarget;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Set;

@Mapper
public interface AdTargetMapper extends BaseMapper<AdTarget> {
    @Select("SELECT ad_id FROM ad_target WHERE dim_type = #{dimType} AND dim_value = #{dimValue}")
    Set<Long> queryAdIdsByDim(@Param("dimType") int dimType, @Param("dimValue") String dimValue);

}
