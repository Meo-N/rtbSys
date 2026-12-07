package com.yuk1.rtbsys.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.BidLog;
import com.yuk1.rtbsys.service.BidDetailBuffer;
import com.yuk1.rtbsys.service.BudgetService;
import com.yuk1.rtbsys.vo.BidVO;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.mapper.AdMapper;
import com.yuk1.rtbsys.service.BidService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 实时竞价主链路实现：多维定向检索 → Vickrey 二价顺延计费（Redis 原子扣预算） → 曝光日志落库。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BidServiceImpl extends ServiceImpl<AdMapper, Ad> implements BidService {
    /** 二价最小加价单位（元），即在次高出价基础上加价 1 分钱 */
    private static final BigDecimal MIN_BID_INCREMENT = new BigDecimal("0.01");

    private final AdMapper adMapper;
    private final BudgetService budgetService;
    private final BidDetailBuffer bidDetailBuffer;

    @Override
    public BidVO findCandidates(BidRequest req) {
        long startMs = System.currentTimeMillis();
        // 去掉横杠正好 32 位，匹配 bid_log.request_id CHAR(32)
        String requestId = UUID.randomUUID().toString().replace("-", "");

        List<Ad> ads = adMapper.findCandidates(
                req.getRegion(),
                req.getAgeBracket(),
                getGender(req.getGender()),
                req.getInterests()
        );

        // 按出价从高到低顺延竞价：遇到预算不足的候选则跳过，继续尝试下一顺位
        BidVO result = null;
        for (int i = 0; i < ads.size(); i++) {
            Ad current = ads.get(i);
            // 二价计费：若有下一顺位则取 min(次高价 + 0.01, 自身出价)；仅剩最后一条时退化为一价
            BigDecimal nextBid = (i + 1 < ads.size()) ? ads.get(i + 1).getBid() : current.getBid();
            BigDecimal payPrice = nextBid.add(MIN_BID_INCREMENT).min(current.getBid());

            if (budgetService.deduct(current.getId(), payPrice, current.getDailyBudget())) {
                log.info("胜出广告ID={}，原出价={}，二价实扣={}", current.getId(), current.getBid(), payPrice);
                result = new BidVO(current, payPrice);
                break;
            }
        }

        // 无论是否命中广告（hasAd=1 或 0）均落盘排查流水
        BidLog bidLog = new BidLog();
        bidLog.setRequestId(requestId);
        if (result != null && result.getWinner() != null) {
            bidLog.setHasAd(1);
            bidLog.setAdId(result.getWinner().getId());
            bidLog.setWinBid(result.getWinner().getBid());
            bidLog.setPayPrice(result.getPayPrice());
        } else {
            bidLog.setHasAd(0);
        }
        bidLog.setCostMs((int) (System.currentTimeMillis() - startMs));
        bidLog.setBidAt(LocalDateTime.now());
        // V2：投递到本地有界队列异步攒批刷盘（可通过 rtb.detail.sync-insert=true 切回 V1 同步基线对照）
        bidDetailBuffer.enqueue(bidLog);

        return result;
    }

    /**
     * 将请求中的性别编码转换为定向表 {@code ad_target.dim_value} 使用的字符串枚举。
     *
     * @param gender 1 男 / 2 女 / 其他未知；为 {@code null} 时表示不限性别
     * @return {@code male} / {@code female} / {@code unknown}，入参为 {@code null} 时返回 {@code null}
     */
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
