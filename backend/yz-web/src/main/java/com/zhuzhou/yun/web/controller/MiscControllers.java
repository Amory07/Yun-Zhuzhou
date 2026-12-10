package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.service.MiscService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Tag(name = "主题线路与资源", description = "6 条预置线路、行政区划、非遗、文物与文创")
@RestController
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
class RouteController {
    private final MiscService miscService;

    @Operation(summary = "主题线路列表", description = "预置 6 条：寻根祭祖、红色初心、工业文明、生态康养、瓷艺体验、长株潭联游")
    @GetMapping
    R<List<ZzRoute>> routes() { return R.ok(miscService.routes()); }

    @Operation(summary = "线路详情", description = "含景点序列、建议时长与部分景点暂停开放标记")
    @GetMapping("/{id}")
    R<Map<String, Object>> detail(@PathVariable Long id) { return R.ok(miscService.routeDetail(id)); }
}

@Tag(name = "基础资源", description = "行政区划、非遗、文物与文创查询")
@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
class ResourceController {
    private final MiscService miscService;

    @Operation(summary = "行政区划", description = "5 区 3 县 1 市，共 9 条")
    @GetMapping("/regions")
    R<List<ZzRegion>> regions() { return R.ok(miscService.regions()); }

    @Operation(summary = "非遗项目", description = "按国家级 1、省级 2、市级 3 筛选")
    @GetMapping("/ich")
    R<List<ZzIchProject>> ich(@RequestParam(required = false) Integer level) { return R.ok(miscService.ich(level)); }

    @Operation(summary = "非遗详情", description = "含历史、工艺、体验、地址与人均预算")
    @GetMapping("/ich/{id}")
    R<ZzIchProject> ichDetail(@PathVariable Long id) {
        ZzIchProject project = miscService.ichDetail(id);
        if (project == null) throw new BizException(ErrorCode.NOT_FOUND, "非遗项目不存在");
        return R.ok(project);
    }

    @Operation(summary = "文物古迹", description = "含文保单位、传统村落与工业遗产")
    @GetMapping("/relics")
    R<List<ZzRelicUnit>> relics() { return R.ok(miscService.relics()); }

    @Operation(summary = "文创商品", description = "无外链商品仅展示，前端不显示购买按钮")
    @GetMapping("/products")
    R<List<ZzProduct>> products() { return R.ok(miscService.products()); }
}

@Tag(name = "文件上传", description = "单图不超过 5 MB，仅 jpg/png/webp")
@RestController
@RequestMapping("/api/v1/content")
@RequiredArgsConstructor
class FileController {
    private final MiscService miscService;

    @Operation(summary = "上传图片", description = "返回 /uploads/{文件名}，可由 Nginx 或内置静态资源服务提供")
    @PostMapping("/upload")
    R<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(Map.of("url", miscService.upload(file)));
    }
}

@Tag(name = "行程规划", description = "按天分组、拖拽排序、门票预算累加，最多 7 天 20 个景点")
@RestController
@RequestMapping("/api/v1/content/plans")
@RequiredArgsConstructor
class PlanController {
    private final MiscService miscService;

    @Operation(summary = "保存行程", description = "同一天超过 5 个景点返回 denseWarning=true 但不阻断保存")
    @PostMapping
    R<Map<String, Object>> save(@Valid @RequestBody Dtos.PlanRequest req) { return R.ok(miscService.savePlan(req)); }

    @Operation(summary = "我的行程")
    @GetMapping
    R<List<ZzTravelPlan>> plans() { return R.ok(miscService.plans()); }

    @Operation(summary = "行程详情")
    @GetMapping("/{id}")
    R<Map<String, Object>> detail(@PathVariable Long id) { return R.ok(miscService.planDetail(id)); }
}
