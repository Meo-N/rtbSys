package com.yuk1.rtbsys.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.vo.BidVO;

/**
 * 实时竞价核心业务接口。
 */
public interface BidService extends IService<Ad> {

    /**
     * 执行完整竞价流程：多维定向检索 → 二价顺延扣减日预算 → 记录曝光日志。
     *
     * @param req 本次竞价请求画像参数
     * @return 胜出广告及二价实扣金额；无候选命中或全部预算不足时返回 {@code null}
     */
    BidVO findCandidates(BidRequest req);
}
