package com.yuk1.rtbsys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuk1.rtbsys.entity.BidLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 竞价曝光日志 {@code bid_log} 数据访问接口。
 * 复用 MyBatis-Plus {@link BaseMapper} 完成基础写入与查询，无需额外 XML 映射。
 */
@Mapper
public interface BidLogMapper extends BaseMapper<BidLog> {
}
