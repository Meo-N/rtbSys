package com.yuk1.rtbsys.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yuk1.rtbsys.entity.BidLog;
import com.yuk1.rtbsys.mapper.BidLogMapper;
import com.yuk1.rtbsys.service.BidLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 竞价曝光日志服务实现（V1 同步落库版）。
 *
 * <p>曝光明细属于可丢可采样的排查数据，因此写库异常必须在此层吞掉并仅通过 SLF4J 记录告警，
 * 避免影响 {@code /bid} 核心竞价返回。
 */
@Slf4j
@Service
public class BidLogServiceImpl extends ServiceImpl<BidLogMapper, BidLog> implements BidLogService {

    @Override
    public void recordSync(BidLog bidLog) {
        try {
            this.save(bidLog);
        } catch (Exception e) {
            log.warn("写入 bid_log 失败, requestId={}", bidLog.getRequestId(), e);
        }
    }
}
