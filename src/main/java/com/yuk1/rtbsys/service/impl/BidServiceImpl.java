package com.yuk1.rtbsys.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.vo.BidVO;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.mapper.AdMapper;
import com.yuk1.rtbsys.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class BidServiceImpl extends ServiceImpl<AdMapper, Ad> implements BidService {
    private static final BigDecimal MIN_BID_INCREMENT = new BigDecimal("0.01");

    private final AdMapper adMapper;
    private final StringRedisTemplate redis;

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

            Long remainFenAfter = deduct(current.getId(), payPrice, current.getDailyBudget());
            if (remainFenAfter != null) {
                BigDecimal remain = BigDecimal.valueOf(remainFenAfter).movePointLeft(2);
                System.out.println("胜出广告ID=" + current.getId()
                        + "，原出价=" + current.getBid()
                        + "，二价实扣=" + payPrice
                        + "，今日剩余预算=" + remain);
                return new BidVO(current, payPrice, remain);
            }
        }

        return null;
    }

    /**
     * 扣减预算（朴素版）：成功返回扣减后的剩余预算（分），余额不足返回 null
     */
    Long deduct(Long adId, BigDecimal payPrice, BigDecimal dailyBudget) {
        String key = "budget:" + adId + ":" + LocalDate.now();

        long dailyBudgetFen = dailyBudget.movePointRight(2).longValue();
        long payPriceFen = payPrice.movePointRight(2).longValue();

        redis.opsForValue().setIfAbsent(key, String.valueOf(dailyBudgetFen));

        long remain = Long.parseLong(Objects.requireNonNull(redis.opsForValue().get(key)));

        if (remain < payPriceFen) {
            return null;
        }
        return redis.opsForValue().decrement(key, payPriceFen);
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
