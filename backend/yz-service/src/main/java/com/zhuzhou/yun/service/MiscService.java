package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MiscService {
    private final ZzRouteMapper routeMapper;
    private final ZzRouteSpotMapper routeSpotMapper;
    private final ZzRegionMapper regionMapper;
    private final ZzIchProjectMapper ichMapper;
    private final ZzRelicUnitMapper relicMapper;
    private final ZzProductMapper productMapper;
    private final ZzTravelPlanMapper planMapper;
    private final ZzPlanItemMapper planItemMapper;
    private final ZzTicketTypeMapper ticketMapper;
    private final ZzScenicSpotMapper spotMapper;
    private final StorageService storageService;

    public List<ZzRoute> routes() {
        return routeMapper.selectList(Wrappers.<ZzRoute>lambdaQuery().eq(ZzRoute::getStatus, 1));
    }

    public Map<String, Object> routeDetail(Long id) {
        ZzRoute route = routeMapper.selectById(id);
        if (route == null) throw new BizException(ErrorCode.PARAM_INVALID, "线路不存在");
        List<ZzRouteSpot> rawItems = routeSpotMapper.selectList(Wrappers.<ZzRouteSpot>lambdaQuery()
                .eq(ZzRouteSpot::getRouteId, id).orderByAsc(ZzRouteSpot::getDayNo, ZzRouteSpot::getSortNo));
        List<Map<String, Object>> items = new ArrayList<>();
        boolean partial = false;
        for (ZzRouteSpot item : rawItems) {
            ZzScenicSpot spot = spotMapper.selectById(item.getSpotId());
            if (spot == null || spot.getStatus() != 1) partial = true;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", item.getId());
            row.put("spotId", item.getSpotId());
            row.put("dayNo", item.getDayNo());
            row.put("sortNo", item.getSortNo());
            row.put("stayMinutes", item.getStayMinutes());
            row.put("spotName", spot == null ? "" : spot.getName());
            row.put("level", spot == null ? null : spot.getLevel());
            row.put("theme", spot == null ? null : spot.getTheme());
            row.put("coverUrl", spot == null ? "" : spot.getCoverUrl());
            row.put("address", spot == null ? "" : spot.getAddress());
            items.add(row);
        }
        return Map.of("route", route, "items", items, "partial", partial);
    }

    public List<ZzRegion> regions() { return regionMapper.selectList(null); }

    public List<ZzIchProject> ich(Integer level) {
        return ichMapper.selectList(Wrappers.<ZzIchProject>lambdaQuery()
                .eq(level != null, ZzIchProject::getLevel, level)
                .eq(ZzIchProject::getStatus, 1).last("limit 200"));
    }

    public ZzIchProject ichDetail(Long id) { return ichMapper.selectById(id); }

    public List<ZzRelicUnit> relics() {
        return relicMapper.selectList(Wrappers.<ZzRelicUnit>lambdaQuery().last("limit 300"));
    }

    public List<ZzProduct> products() {
        return productMapper.selectList(Wrappers.<ZzProduct>lambdaQuery().eq(ZzProduct::getStatus, 1));
    }

    public String upload(MultipartFile file) { return storageService.upload(file); }

    @Transactional
    public Map<String, Object> savePlan(Dtos.PlanRequest req) {
        int maxDay = req.getItems().stream().mapToInt(Dtos.PlanRequest.PlanItem::getDayNo).max().orElse(0);
        if (maxDay > 7 || req.getItems().size() > 20) {
            throw new BizException(ErrorCode.PARAM_INVALID, "行程最多 7 天 20 个景点");
        }
        Map<Integer, Long> perDay = new HashMap<>();
        req.getItems().forEach(i -> perDay.merge(i.getDayNo(), 1L, Long::sum));
        boolean dense = perDay.values().stream().anyMatch(v -> v > 5);
        ZzTravelPlan plan = ZzTravelPlan.builder().userId(CurrentUser.id()).planName(req.getPlanName())
                .days(maxDay).build();
        planMapper.insert(plan);
        BigDecimal budget = BigDecimal.ZERO;
        for (Dtos.PlanRequest.PlanItem item : req.getItems()) {
            planItemMapper.insert(ZzPlanItem.builder().planId(plan.getId()).spotId(item.getSpotId())
                    .dayNo(item.getDayNo()).sortNo(item.getSortNo()).build());
            budget = budget.add(ticketMapper.selectList(Wrappers.<ZzTicketType>lambdaQuery()
                            .eq(ZzTicketType::getSpotId, item.getSpotId()).eq(ZzTicketType::getStatus, 1))
                    .stream().map(ZzTicketType::getPrice).filter(Objects::nonNull)
                    .min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        }
        return Map.of("planId", plan.getId(), "budget", budget, "denseWarning", dense);
    }

    public List<ZzTravelPlan> plans() {
        return planMapper.selectList(Wrappers.<ZzTravelPlan>lambdaQuery().eq(ZzTravelPlan::getUserId, CurrentUser.id()));
    }

    public Map<String, Object> planDetail(Long id) {
        ZzTravelPlan plan = planMapper.selectById(id);
        if (plan == null) throw new BizException(ErrorCode.PARAM_INVALID, "行程不存在");
        return Map.of("plan", plan, "items", planItemMapper.selectList(Wrappers.<ZzPlanItem>lambdaQuery()
                .eq(ZzPlanItem::getPlanId, id).orderByAsc(ZzPlanItem::getDayNo, ZzPlanItem::getSortNo)));
    }
}
