package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.service.SpotService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "景点与票务", description = "首页聚合、五维检索、景点详情、时段余量与猜你想去")
@RestController
@RequestMapping("/api/v1/spots")
@RequiredArgsConstructor
public class SpotController {
    private final SpotService spotService;
    private final com.zhuzhou.yun.service.RecommendService recommendService;

    @Operation(summary = "首页聚合", description = "一次请求返回轮播5张、五大主题、今日推荐6条与首页专题")
    @GetMapping("/home")
    public R<Vos.HomeVO> home() { return R.ok(spotService.home()); }

    @Operation(summary = "景点检索", description = "示例：keyword=炎帝陵&regionId=8&level=5&theme=古&sort=hot&pageNum=1&pageSize=10")
    @GetMapping
    public R<Object> search(Dtos.SpotQuery q) { return R.ok(spotService.search(q)); }

    @Operation(summary = "景点详情", description = "示例 id=1 炎帝陵景区；含票种、周边3个景点、评价前5条与推荐6条")
    @GetMapping("/{id}")
    public R<Vos.SpotDetailVO> detail(@PathVariable Long id) { return R.ok(spotService.detail(id)); }

    @Operation(summary = "查询某日时段余量", description = "示例 date=2026-12-10")
    @GetMapping("/{id}/slots")
    public R<List<Vos.TicketVO>> slots(@PathVariable Long id, @RequestParam String date) {
        return R.ok(spotService.slots(id, LocalDate.parse(date)));
    }

    @Operation(summary = "猜你想去", description = "混合推荐 6 条，返回推荐理由：协同过滤/同主题/热门")
    @GetMapping("/{id}/recommend")
    public R<List<Vos.RecommendVO>> recommend(@PathVariable Long id, @RequestParam(required = false) Long regionId,
                                              @RequestParam(required = false) String theme) {
        return R.ok(recommendService.recommend(id, regionId, theme, 6));
    }
}
