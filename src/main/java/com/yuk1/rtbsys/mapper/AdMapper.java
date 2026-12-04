package com.yuk1.rtbsys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuk1.rtbsys.entity.Ad;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AdMapper extends BaseMapper<Ad> {

    List<Ad> findCandidates(@Param("region") String region,
                            @Param("ageBracket") String ageBracket,
                            @Param("gender") String gender,
                            @Param("interests") String interests);
}
