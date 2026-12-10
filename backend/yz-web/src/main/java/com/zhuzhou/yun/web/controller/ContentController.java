package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "攻略社区", description = "攻略发布审核、两级评论、点赞收藏举报与站内信")
@RestController
@RequestMapping("/api/v1/content")
@RequiredArgsConstructor
public class ContentController {
    private final ContentService contentService;

    @Operation(summary = "发布攻略", description = "正文 50—5000 字、配图 1—9 张，提交后进入待审")
    @PostMapping("/strategies")
    @PreAuthorize("hasAuthority('content:publish')")
    public R<ZzStrategy> publish(@Valid @RequestBody Dtos.StrategyRequest req) { return R.ok(contentService.publish(req)); }

    @Operation(summary = "攻略列表", description = "仅返回审核通过内容")
    @GetMapping("/strategies")
    public R<List<ZzStrategy>> strategies(Dtos.PageQuery q) { return R.ok(contentService.published(q)); }

    @Operation(summary = "攻略详情", description = "示例 id=1 炎帝陵一日寻根之旅完整攻略")
    @GetMapping("/strategies/{id}")
    public R<ZzStrategy> strategy(@PathVariable Long id) { return R.ok(contentService.detail(id)); }

    @Operation(summary = "发布或回复评论", description = "parentId 为 0 表示一级，回复仅支持两级")
    @PostMapping("/comments")
    public R<ZzComment> comment(@Valid @RequestBody Dtos.CommentRequest req) { return R.ok(contentService.comment(req)); }

    @Operation(summary = "评论列表", description = "示例 targetType=strategy&targetId=1")
    @GetMapping("/comments")
    public R<List<ZzComment>> comments(@RequestParam String targetType, @RequestParam Long targetId) {
        return R.ok(contentService.comments(targetType, targetId));
    }

    @Operation(summary = "点赞或取消点赞", description = "同一用户对同一目标唯一")
    @PostMapping("/likes")
    public R<Void> like(@Valid @RequestBody Dtos.TargetRequest req) { contentService.like(req); return R.ok(); }

    @Operation(summary = "收藏或取消收藏", description = "个人中心收藏入口数据源")
    @PostMapping("/favorites")
    public R<Void> favorite(@Valid @RequestBody Dtos.TargetRequest req) { contentService.favorite(req); return R.ok(); }

    @Operation(summary = "我的收藏")
    @GetMapping("/favorites")
    public R<List<ZzFavorite>> favorites() { return R.ok(contentService.favorites()); }

    @Operation(summary = "举报", description = "累计 3 次自动转人工复核")
    @PostMapping("/reports")
    public R<Void> report(@Valid @RequestBody Dtos.ReportRequest req) { contentService.report(req); return R.ok(); }

    @Operation(summary = "站内信", description = "支付、核销、退款、审核结果四个场景必发")
    @GetMapping("/messages")
    public R<List<ZzMessage>> messages() { return R.ok(contentService.messages()); }
}
