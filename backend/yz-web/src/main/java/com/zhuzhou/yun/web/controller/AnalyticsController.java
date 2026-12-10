package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.service.AnalyticsService;
import com.zhuzhou.yun.service.SpotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "数据看板", description = "实时客流、预约趋势、客源地、热度榜与消费转化漏斗")
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    private final SpotService spotService;

    @Operation(summary = "首页五项指标", description = "今日预约量、已核销量、在园估算、营收与转化率")
    @GetMapping("/overview")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<Vos.AnalyticsOverviewVO> overview() { return R.ok(analyticsService.overview()); }

    @Operation(summary = "预约趋势", description = "近 30 天按日折线，无数据补 0 不断线")
    @GetMapping("/trend")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<List<Map<String, Object>>> trend(@RequestParam(defaultValue = "30") int days) {
        return R.ok(analyticsService.trend(days));
    }

    @Operation(summary = "客源地分布", description = "按手机号归属地省级聚合前 10，本市单列")
    @GetMapping("/origin")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<List<Map<String, Object>>> origin() { return R.ok(analyticsService.origin()); }

    @Operation(summary = "热度榜", description = "按热度分前 20，含 PV/FAV/ORD/评分四项分解")
    @GetMapping("/hot")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<List<Vos.HotSpotVO>> hot(@RequestParam(defaultValue = "20") int limit) {
        return R.ok(spotService.hotRanking(limit));
    }

    @Operation(summary = "消费与转化漏斗", description = "曝光—详情—下单—支付—核销，为 0 时显示 —")
    @GetMapping("/funnel")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<List<Map<String, Object>>> funnel() { return R.ok(analyticsService.funnel()); }
}
