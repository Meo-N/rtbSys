package com.yuk1.rtbsys.service;

import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.Ad;
import com.baomidou.mybatisplus.spring.service.IService;

public interface BidService extends IService<Ad> {
    Ad findCandidates(BidRequest req);
}
