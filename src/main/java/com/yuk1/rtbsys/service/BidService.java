package com.yuk1.rtbsys.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.vo.BidVO;

public interface BidService extends IService<Ad> {
    BidVO findCandidates(BidRequest req);
}
