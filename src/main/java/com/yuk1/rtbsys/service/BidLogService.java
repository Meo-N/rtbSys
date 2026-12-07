package com.yuk1.rtbsys.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yuk1.rtbsys.entity.BidLog;

/**
 * 竞价曝光日志业务接口。
 */
public interface BidLogService extends IService<BidLog> {

    /**
     * V1 同步落库：将单条竞价明细直接写入 {@code bid_log}。
     * 内部已做异常隔离（写库失败仅记告警日志，绝不向竞价主链路抛异常）。
     *
     * @param bidLog 本次竞价曝光日志实体
     */
    void recordSync(BidLog bidLog);
}
