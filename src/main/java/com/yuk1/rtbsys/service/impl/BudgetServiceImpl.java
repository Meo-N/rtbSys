package com.yuk1.rtbsys.service.impl;

import com.yuk1.rtbsys.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 基于 Redis + Lua 脚本的广告日预算原子扣减实现。
 *
 * <p>设计要点：
 * <ul>
 *   <li>按自然日（{@code yyyyMMdd}）分桶，跨天自动启用新预算额度；</li>
 *   <li>金额在 Redis 内统一以整数「分」存储（配合 Lua 原子执行），消除浮点误差并杜绝并发超扣。</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");
    /**
     * 原子预算扣减脚本。
     * KEYS[1] = budget:{adId}:{date} 剩余预算(分)
     * KEYS[2] = spent:{adId}:{date}  累计消耗(分)
     * ARGV[1] = 本次扣减额(分)
     * ARGV[2] = 日预算(分)，key 缺失时用于播种（设 172800 秒即 48 小时 TTL 自动过期历史分桶）
     * 返回：1 = 扣减成功；0 = 余额不足（含播种后仍不足）
     */
    private static final String DEDUCT_LUA = """
            local bal = redis.call("GET", KEYS[1])
            if not bal then
                bal = ARGV[2]
                redis.call("SET", KEYS[1], bal, "EX", 172800)
                redis.call("SET", KEYS[2], 0, "EX", 172800)
            end
            local amt = tonumber(ARGV[1])
            local remain = tonumber(bal)
            if remain < amt then
                return 0
            end
            redis.call("DECRBY", KEYS[1], amt)
            redis.call("INCRBY", KEYS[2], amt)
            return 1
            """;

    private static final RedisScript<Long> DEDUCT_SCRIPT = new DefaultRedisScript<>(DEDUCT_LUA, Long.class);

    private final StringRedisTemplate stringRedisTemplate;


    @Override
    public boolean deduct(Long adId, BigDecimal payPrice, BigDecimal dailyBudget) {
        String today = LocalDate.now().format(DATE_FMT);
        List<String> keys = List.of(budgetKey(adId, today), spentKey(adId, today));
        Long result = stringRedisTemplate.execute(
                DEDUCT_SCRIPT,
                keys,
                String.valueOf(toCent(payPrice)),
                String.valueOf(toCent(dailyBudget)));
        return result != null && result == 1;
    }

    /** 构造当日剩余预算 Redis Key：{@code budget:{adId}:{yyyyMMdd}} */
    private String budgetKey(Long adId, String date) {
        return "budget:" + adId + ":" + date;
    }

    /** 构造当日累计消耗 Redis Key：{@code spent:{adId}:{yyyyMMdd}} */
    private String spentKey(Long adId, String date) {
        return "spent:" + adId + ":" + date;
    }

    /** 将金额从「元」无损换算为整数「分」（小数点右移两位），供 Redis Lua 整数算术使用 */
    private static long toCent(BigDecimal value) {
        return value.movePointRight(2).longValue();
    }
}