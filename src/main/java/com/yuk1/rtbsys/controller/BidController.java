package com.yuk1.rtbsys.controller;

import com.yuk1.rtbsys.common.ApiResult;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.service.BidService;
import com.yuk1.rtbsys.vo.BidVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 实时竞价入口控制器，对外暴露媒体流量方请求接口。
 */
@RestController
@RequiredArgsConstructor
public class BidController {
    private final BidService bidService;

    /**
     * 接收实时竞价请求，返回二价竞价胜出的广告及扣费结果。
     *
     * @param req 用户实时画像与定向条件
     * @return 统一响应；未命中可用广告时 {@code data} 为 {@code null}
     */
    @GetMapping("/bid")
    public ApiResult<BidVO> bid(BidRequest req) {
        BidVO vo = bidService.findCandidates(req);
        return ApiResult.success(vo);
    }
}
