package com.yuk1.rtbsys.controller;

import com.yuk1.rtbsys.common.ApiResult;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BidController {
    private final BidService bidService;
    @GetMapping("/bid")
    public ApiResult<?> bid(BidRequest req) {
        System.out.println("查询出价");
        Ad ad = bidService.findCandidates(req);
        return ApiResult.success(ad);
    }
}
