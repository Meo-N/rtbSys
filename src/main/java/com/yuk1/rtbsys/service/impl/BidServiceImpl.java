package com.yuk1.rtbsys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yuk1.rtbsys.dto.BidRequest;
import com.yuk1.rtbsys.entity.Ad;
import com.yuk1.rtbsys.mapper.AdMapper;
import com.yuk1.rtbsys.mapper.AdTargetMapper;
import com.yuk1.rtbsys.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BidServiceImpl extends ServiceImpl<AdMapper, Ad> implements BidService {
    private final AdMapper adMapper;
    private final AdTargetMapper adTargetMapper;

    @Override
    public Ad findCandidates(BidRequest req) {
        //根据 req 查找符合条件的广告 id 列表
        Set<Long> matchedAdIds = adTargetMapper.queryAdIdsByDim(1, req.getRegion());
        matchedAdIds.retainAll(adTargetMapper.queryAdIdsByDim(2, req.getAgeBracket()));
        matchedAdIds.retainAll(adTargetMapper.queryAdIdsByDim(3, getGender(req.getGender())));
        matchedAdIds.retainAll(adTargetMapper.queryAdIdsByDim(4, req.getInterests()));
        //按 bid 从高到低排序返回查找结果
        List<Ad> ads = adMapper.selectList(new QueryWrapper<Ad>().lambda().eq(Ad::getStatus, 1).in(Ad::getId, matchedAdIds).orderByDesc(Ad::getBid));
        //如果有匹配的广告返回第一个值，否则返回 null
        return ads.isEmpty() ? null : ads.getFirst();
    }

    private String getGender(Integer gender) {
        return gender == 1 ? "male" : gender == 2 ? "female" : "unknown";
    }
}
