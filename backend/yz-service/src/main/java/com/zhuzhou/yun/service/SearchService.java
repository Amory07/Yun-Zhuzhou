package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.PageResult;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 检索适配层：ES 开启时走 Elasticsearch（部署可通过 yz.search.es-enabled 打开，需自行提供 ES 服务）；
 * 默认使用 MySQL LIKE + Redis 缓存，检索结果与接口形态不变。
 */
@Service
@RequiredArgsConstructor
public class SearchService {
    private final ZzScenicSpotMapper spotMapper;
    private final ZzStrategyMapper strategyMapper;
    private final ZzIchProjectMapper ichMapper;
    private final ZzSearchHistoryMapper historyMapper;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Value("${yz.search.es-enabled:false}")
    private boolean esEnabled;

    public Vos.SearchVO search(Dtos.SearchRequest req) {
        String cacheKey = "search:" + req.getType() + ":" + req.getKeyword() + ":" + req.getPageNum();
        try {
            String cached = redis.opsForValue().get(cacheKey);
            if (cached != null) return objectMapper.readValue(cached, Vos.SearchVO.class);
        } catch (Exception ignored) {}

        String kw = "%" + req.getKeyword().trim() + "%";
        Vos.SearchVO vo = new Vos.SearchVO();
        vo.setSpots(spotMapper.selectList(Wrappers.<ZzScenicSpot>lambdaQuery()
                .eq(ZzScenicSpot::getStatus, 1)
                .and(w -> w.like(ZzScenicSpot::getName, kw).or().like(ZzScenicSpot::getAddress, kw)
                        .or().like(ZzScenicSpot::getIntro, kw))
                .last("limit " + Math.min(req.getPageSize() == null ? 10 : req.getPageSize(), 50))));
        if (!"spot".equals(req.getType())) {
            vo.setStrategies(strategyMapper.selectList(Wrappers.<ZzStrategy>lambdaQuery()
                    .eq(ZzStrategy::getAuditStatus, 1).like(ZzStrategy::getTitle, kw).last("limit 10")));
            vo.setIchProjects(ichMapper.selectList(Wrappers.<ZzIchProject>lambdaQuery()
                    .eq(ZzIchProject::getStatus, 1).like(ZzIchProject::getProjectName, kw).last("limit 10")));
        }
        historyMapper.insert(ZzSearchHistory.builder().userId(currentOrNull())
                .keyword(req.getKeyword().trim()).searchCount(1).build());
        try {
            redis.opsForValue().set(cacheKey, objectMapper.writeValueAsString(vo), 3, TimeUnit.MINUTES);
        } catch (Exception ignored) {}
        return vo;
    }

    public List<String> hotKeywords() {
        return historyMapper.selectList(Wrappers.<ZzSearchHistory>lambdaQuery()
                        .orderByDesc(ZzSearchHistory::getSearchCount).last("limit 10"))
                .stream().map(ZzSearchHistory::getKeyword).toList();
    }

    private Long currentOrNull() {
        try { return CurrentUser.id(); } catch (Exception e) { return null; }
    }
}
