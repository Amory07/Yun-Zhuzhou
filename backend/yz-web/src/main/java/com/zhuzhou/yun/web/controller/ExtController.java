package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.service.ExtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "补充模块", description = "客服FAQ、活动公告、便民信息、投诉、打卡分享、问答、发票、套餐与会员等级")
@RestController
@RequestMapping("/api/v1/ext")
@RequiredArgsConstructor
public class ExtController {
    private final ExtService extService;

    @Operation(summary = "客服知识库列表")
    @GetMapping("/faqs")
    public R<List<ZzFaq>> faqs() { return R.ok(extService.faqs()); }

    @Operation(summary = "智能问答", description = "匹配知识库问题或关键词，未命中返回空")
    @GetMapping("/faq/ask")
    public R<ZzFaq> ask(@RequestParam String question) { return R.ok(extService.askFaq(question)); }

    @Operation(summary = "新增知识库条目", description = "运营人员可编辑，规则变更即时生效")
    @PostMapping("/faqs")
    @PreAuthorize("hasAuthority('faq:edit')")
    public R<Void> saveFaq(@Valid @RequestBody Dtos.FaqRequest req) { extService.saveFaq(req); return R.ok(); }

    @Operation(summary = "删除知识库条目")
    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAuthority('faq:edit')")
    public R<Void> deleteFaq(@PathVariable Long id) { extService.deleteFaq(id); return R.ok(); }

    @Operation(summary = "活动日历")
    @GetMapping("/events")
    public R<List<ZzEvent>> events() { return R.ok(extService.events()); }

    @Operation(summary = "新增活动")
    @PostMapping("/events")
    @PreAuthorize("hasAuthority('event:edit')")
    public R<Void> saveEvent(@Valid @RequestBody Dtos.EventRequest req) { extService.saveEvent(req); return R.ok(); }

    @Operation(summary = "景区公告", description = "spotId 为空表示全市公告")
    @GetMapping("/notices")
    public R<List<ZzNotice>> notices(@RequestParam(required = false) Long spotId) { return R.ok(extService.notices(spotId)); }

    @Operation(summary = "发布公告")
    @PostMapping("/notices")
    @PreAuthorize("hasAuthority('event:edit')")
    public R<Void> saveNotice(@Valid @RequestBody Dtos.NoticeRequest req) { extService.saveNotice(req); return R.ok(); }

    @Operation(summary = "便民信息", description = "厕所、医疗点、停车与无障碍设施")
    @GetMapping("/convenience")
    public R<List<ZzConvenience>> convenience(@RequestParam Long spotId) { return R.ok(extService.convenience(spotId)); }

    @Operation(summary = "提交投诉建议", description = "单向工单，不做即时通讯")
    @PostMapping("/complaints")
    public R<Void> complaint(@Valid @RequestBody Dtos.ComplaintRequest req) { extService.submitComplaint(req); return R.ok(); }

    @Operation(summary = "投诉工单列表")
    @GetMapping("/complaints")
    @PreAuthorize("hasAuthority('complaint:handle')")
    public R<List<ZzComplaint>> complaints() { return R.ok(extService.complaints()); }

    @Operation(summary = "处理投诉工单")
    @PutMapping("/complaints/{id}")
    @PreAuthorize("hasAuthority('complaint:handle')")
    public R<Void> handleComplaint(@PathVariable Long id, @RequestParam Integer status, @RequestParam String reply) {
        extService.handleComplaint(id, status, reply); return R.ok();
    }

    @Operation(summary = "景点打卡", description = "同景点同日只记录一次")
    @PostMapping("/check-in/{spotId}")
    public R<ZzCheckIn> checkIn(@PathVariable Long spotId) { return R.ok(extService.checkIn(spotId)); }

    @Operation(summary = "我的足迹")
    @GetMapping("/check-ins")
    public R<List<ZzCheckIn>> checkIns() { return R.ok(extService.checkIns()); }

    @Operation(summary = "生成分享海报记录")
    @PostMapping("/share/{targetType}/{targetId}")
    public R<Void> share(@PathVariable String targetType, @PathVariable Long targetId) {
        extService.share(targetType, targetId); return R.ok();
    }

    @Operation(summary = "我的搜索历史")
    @GetMapping("/search-history")
    public R<List<ZzSearchHistory>> history() { return R.ok(extService.searchHistory()); }

    @Operation(summary = "景点问答")
    @GetMapping("/questions")
    public R<List<ZzQuestion>> questions(@RequestParam Long spotId) { return R.ok(extService.questions(spotId)); }

    @Operation(summary = "提问")
    @PostMapping("/questions")
    public R<Void> ask(@Valid @RequestBody Dtos.QuestionRequest req) { extService.ask(req); return R.ok(); }

    @Operation(summary = "回答问题", description = "运营人员答复，不做多人即时聊天")
    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<Void> answer(@PathVariable Long id, @RequestParam String answer) { extService.answer(id, answer); return R.ok(); }

    @Operation(summary = "发票申请")
    @GetMapping("/invoices")
    public R<List<ZzInvoice>> invoices() { return R.ok(extService.invoices()); }

    @Operation(summary = "申请发票")
    @PostMapping("/invoices")
    public R<Void> applyInvoice(@Valid @RequestBody Dtos.InvoiceRequest req) { extService.applyInvoice(req); return R.ok(); }

    @Operation(summary = "套餐联票")
    @GetMapping("/bundles")
    public R<List<ZzBundle>> bundles() { return R.ok(extService.bundles()); }

    @Operation(summary = "新建套餐联票")
    @PostMapping("/bundles")
    @PreAuthorize("hasAuthority('resource:edit')")
    public R<Void> saveBundle(@Valid @RequestBody Dtos.BundleRequest req) { extService.saveBundle(req); return R.ok(); }

    @Operation(summary = "可用优惠券", description = "游客下单页可领取的券模板")
    @GetMapping("/coupons")
    public R<List<ZzCoupon>> coupons() { return R.ok(extService.availableCoupons()); }

    @Operation(summary = "会员等级权益")
    @GetMapping("/member-levels")
    public R<List<ZzMemberLevel>> memberLevels() { return R.ok(extService.memberLevels()); }
}
