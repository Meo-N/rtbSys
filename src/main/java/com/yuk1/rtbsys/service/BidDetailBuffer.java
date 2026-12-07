package com.yuk1.rtbsys.service;

import com.yuk1.rtbsys.entity.BidLog;

/**
 * 竞价明细异步落库缓冲接口（本地有界队列 + 后台单线程批量刷盘）。
 */
public interface BidDetailBuffer {

    /**
     * 主链路入队一条竞价明细；队列满时直接丢弃（可采样），绝不阻塞、绝不抛异常。
     *
     * @param detail 竞价明细实体
     */
    void enqueue(BidLog detail);

    /**
     * 获取自启动以来因队列满而丢弃的明细总数。
     *
     * @return 累计丢弃条数
     */
    long droppedTotal();

    /**
     * 获取自启动以来后台批量成功落库的明细总数。
     *
     * @return 累计落库条数
     */
    long flushedTotal();
}
