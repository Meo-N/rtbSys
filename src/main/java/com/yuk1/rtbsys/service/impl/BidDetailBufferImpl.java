package com.yuk1.rtbsys.service.impl;

import com.yuk1.rtbsys.entity.BidLog;
import com.yuk1.rtbsys.service.BidDetailBuffer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * M7 · 竞价明细异步落库缓冲。
 *
 * <p><b>职责</b>：承接主链路 {@code /bid} 在 return 前 enqueue 的 {@link BidLog}，
 * 由一条常驻后台线程攒批（{@code BATCH_SIZE} 条或 {@code FLUSH_MS} 毫秒触发其一）后
 * 批量 INSERT 进 {@code bid_log}。
 *
 * <p><b>为什么不用同步单条 INSERT</b>：M1 基线每条竞价都同步写一行，写入延迟直接计入链路；
 * 明细属于「可丢、可采样」数据（见《数据库设计说明》§四），没必要为它阻塞主链路。
 * 改成内存队列 + 批量刷盘后，主链路只做一次 {@code offer()}（µs 级），写入吞吐由后台线程决定。
 *
 * <p><b>队列满的处理</b>：用 {@link ArrayBlockingQueue}（有界），容量 {@code QUEUE_CAP}。
 * 队列满时 {@code offer()} 返回 false，直接丢弃这条明细（可采样），<b>绝不阻塞、绝不抛异常</b>。
 * 兜底 / 空广告这类低价值明细本就是最先可丢的；正常负载（数十 QPS）下队列几乎不会满。
 *
 * <p><b>与 billing_event 的分级</b>：计费事件走 Kafka（不可丢），竞价明细走本地队列（可丢）。
 * 同一份数据按「丢了有没有业务后果」分两条不同的管道，这是本项目最核心的设计取舍。
 */
@Slf4j
@Service
public class BidDetailBufferImpl implements BidDetailBuffer, InitializingBean, DisposableBean {
    /**
     * 队列容量：有界，防止流量尖峰把内存打爆
     */
    private static final int QUEUE_CAP = 10_000;
    /**
     * 攒够这么多条就触发一次批量刷盘
     */
    private static final int BATCH_SIZE = 500;
    /**
     * 或最多等这么久（毫秒）也触发一次刷盘，避免低流量时尾部明细迟迟不落库
     */
    private static final long FLUSH_MS = 200;

    private volatile boolean running = true;

    /**
     * 测量专用开关（默认 false）。置 true 时 enqueue 退化为「同步单条 INSERT」，
     * 模拟 M1 基线的写入路径，用于产出 M7「写吞吐由 A 提升至 B」的 A 值。
     * 正常压测与演示必须保持 false（走队列 + 后台批量刷盘）。
     */
    @Value("${rtb.detail.sync-insert:false}")
    private boolean syncInsert;
    private final JdbcTemplate jdbc;
    private static final String SQL = """
            INSERT INTO bid_log
                (request_id, ad_id, has_ad, win_bid, pay_price, cost_ms, bid_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

    private final ArrayBlockingQueue<BidLog> queue = new ArrayBlockingQueue<>(QUEUE_CAP);

    private final Thread flush;

    private final AtomicLong droppedCount = new AtomicLong(0);
    private final AtomicLong flushedCount = new AtomicLong(0);

    public BidDetailBufferImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.flush = new Thread(this::loop, "bid-detail-flush");
        this.flush.setDaemon(true);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.flush.start();
    }

    @Override
    public void destroy() throws Exception {
        this.running = false;
        this.flush.interrupt();
        // 先等待后台刷盘线程自己把在途批次与队列刷完退出，再兜底扫尾
        try {
            this.flush.join(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        while (!queue.isEmpty()) {
            drainUpTo(BATCH_SIZE);
        }
    }

    @Override
    public void enqueue(BidLog detail) {
        if (syncInsert) {
            // 测量专用：单条同步落库，写入延迟直接计入主链路（即 M1 基线行为，作「优化前 A」）
            try {
                jdbc.update(SQL, toParams(detail));
            } catch (Exception e) {
                log.warn("sync-insert 单条落 bid_log 失败（忽略）: {}", e.getMessage());
            }
            return;
        }
        if (!queue.offer(detail)) {
            long d = droppedCount.incrementAndGet();
            if (d % 1000 == 1) {
                log.warn("bid_log 队列已满(容量{})，丢弃可采样明细，累计 dropped={}", QUEUE_CAP, d);
            }
        }
    }

    @Override
    public long droppedTotal() {
        return droppedCount.get();
    }

    @Override
    public long flushedTotal() {
        return flushedCount.get();
    }

    private void loop() {
        List<BidLog> batch = new ArrayList<>(BATCH_SIZE);
        while (running) {
            try {
                // 1) 等待第一条数据。没有数据重新等
                BidLog first = queue.poll(FLUSH_MS, TimeUnit.MILLISECONDS);
                if (first == null) continue;
                batch.add(first);
                // 2）数据满了先打包 BATCH_SIZE 条
                queue.drainTo(batch, BATCH_SIZE - batch.size());
                if (batch.size() >= BATCH_SIZE) {
                    // 处理 batch
                    flush(batch);
                    batch.clear();
                    continue;
                }
                // 3）数据没满，等待 FLUSH_MS 毫秒，最多打包 BATCH_SIZE 条
                long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(FLUSH_MS);
                while (batch.size() < BATCH_SIZE) {
                    long remain = deadline - System.nanoTime();
                    if (remain <= 0) break;
                    BidLog next = queue.poll(remain, TimeUnit.NANOSECONDS);
                    if (next == null) break;
                    batch.add(next);
                }
                // 满载或超时，处理 batch
                flush(batch);
                batch.clear();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e){
                log.error("bid-detail-flusher 异常: {}", e.getMessage()); // 仅记日志，不退出循环
                batch.clear();                              // 本批清空，避免坏数据反复刷导致卡死
            }
        }
        // 停机退出前：先把在途未刷的 batch 落库，再排空队列残余
        if (!batch.isEmpty()) {
            flush(batch);
            batch.clear();
        }
        while (!queue.isEmpty()) {
            drainUpTo(BATCH_SIZE);
        }
    }

    private void flush(List<BidLog> batch) {
        int n = batch.size();
        List<Object[]> list = batch.stream().map(this::toParams).toList();
        try {
            jdbc.batchUpdate(SQL, list);
            flushedCount.addAndGet(n);
        } catch (Exception e) {
            // 落库失败：丢弃本批（明细可丢），记录但不影响主链路
            log.error("批量落 bid_log 失败（丢弃本批 {} 条）: {}", n, e.getMessage());
        }
    }

    /** 从队列取出至多 max 条并批量落库 */
    private void drainUpTo(int max) {
        List<BidLog> batch = new ArrayList<>(max);
        queue.drainTo(batch, max);
        if (!batch.isEmpty()) {
            flush(batch);
        }
    }

    /**
     * 单条明细 → INSERT 参数数组（同步单条与批量刷盘共用）
     */
    private Object[] toParams(BidLog l) {
        return new Object[]{
                l.getRequestId(), l.getAdId(), l.getHasAd(),
                l.getWinBid(), l.getPayPrice(),
                l.getCostMs(),
                l.getBidAt()
        };
    }
}
