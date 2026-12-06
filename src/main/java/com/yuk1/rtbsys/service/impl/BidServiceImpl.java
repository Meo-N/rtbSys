package com.yuk1.rtbsys.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.service.BudgetService;
import com.yuk1.rtbsys.vo.BidVO;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.mapper.AdMapper;
import com.yuk1.rtbsys.service.BidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BidServiceImpl extends ServiceImpl<AdMapper, Ad> implements BidService {
    private static final BigDecimal MIN_BID_INCREMENT = new BigDecimal("0.01");

    private final AdMapper adMapper;
    private final BudgetService budgetService;

    @Override
    public BidVO findCandidates(BidRequest req) {
        List<Ad> ads = adMapper.findCandidates(
                req.getRegion(),
                req.getAgeBracket(),
                getGender(req.getGender()),
                req.getInterests()
        );

        for (int i = 0; i < ads.size(); i++) {
            Ad current = ads.get(i);
            BigDecimal nextBid = (i + 1 < ads.size()) ? ads.get(i + 1).getBid() : current.getBid();
            BigDecimal payPrice = nextBid.add(MIN_BID_INCREMENT).min(current.getBid());

            if (budgetService.deduct(current.getId(), payPrice, current.getDailyBudget())) {
                log.info("胜出广告ID={}，原出价={}，二价实扣={}", current.getId(), current.getBid(), payPrice);
                return new BidVO(current, payPrice);
            }
        }

        return null;
    }

    private String getGender(Integer gender) {
        if (gender == null) {
            return null;
        }
        return switch (gender) {
            case 1 -> "male";
            case 2 -> "female";
            default -> "unknown";
        };
    }
}
