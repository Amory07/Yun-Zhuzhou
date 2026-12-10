package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.service.ContentService;
import com.zhuzhou.yun.service.OperationService;
import com.zhuzhou.yun.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "运营管理", description = "内容审核、资源库、商户资质、票种时段、优惠券专题、用户权限与审计日志")
@RestController
@RequestMapping("/api/v1/operation")
@RequiredArgsConstructor
public class OperationController {
    private final OperationService operationService;
    private final ContentService contentService;
    private final OrderService orderService;

    @Operation(summary = "待审队列", description = "攻略、评论、商户资料三类待审")
    @GetMapping("/audits")
    @PreAuthorize("hasAuthority('content:audit')")
    public R<Map<String, Object>> audits() {
        return R.ok(Map.of("strategies", contentService.pendingAudit(), "merchants", operationService.merchants()));
    }

    @Operation(summary = "攻略审核", description = "驳回理由不少于 10 字，通过后站内信通知作者")
    @PostMapping("/audits/strategies")
    @PreAuthorize("hasAuthority('content:audit')")
    public R<Void> auditStrategy(@Valid @RequestBody Dtos.AuditRequest req) { contentService.audit(req); return R.ok(); }

    @Operation(summary = "商户资质审核")
    @PostMapping("/audits/merchants/{id}")
    @PreAuthorize("hasAuthority('merchant:edit')")
    public R<Void> auditMerchant(@PathVariable Long id, @RequestParam boolean pass) {
        operationService.auditMerchant(id, pass); return R.ok();
    }

    @Operation(summary = "退款审批", description = "通过 5→6 回滚库存与券；驳回 5→1 并记录理由")
    @PostMapping("/refunds/{id}/audit")
    @PreAuthorize("hasAuthority('refund:audit')")
    public R<Void> auditRefund(@PathVariable Long id, @RequestParam boolean pass, @RequestParam(required = false) String reason) {
        orderService.auditRefund(id, pass, reason); return R.ok();
    }

    @Operation(summary = "退款单列表")
    @GetMapping("/refunds")
    @PreAuthorize("hasAuthority('refund:audit')")
    public R<List<ZzRefund>> refunds() {
        return R.ok(orderService.getRefunds());
    }

    @Operation(summary = "资源库", description = "type 取 spot/route/ich/relic/product；删除为逻辑删除")
    @GetMapping("/resources/{type}")
    @PreAuthorize("hasAuthority('resource:edit')")
    public R<Map<String, Object>> resources(@PathVariable String type) { return R.ok(operationService.resources(type)); }

    @Operation(summary = "删除资源", description = "被线路或订单引用时提示引用条数")
    @DeleteMapping("/resources/{type}/{id}")
    @PreAuthorize("hasAuthority('resource:edit')")
    public R<Void> deleteResource(@PathVariable String type, @PathVariable Long id) {
        operationService.deleteResource(type, id); return R.ok();
    }

    @Operation(summary = "票种列表", description = "可按 spotId 过滤；管理端票种表格数据源")
    @GetMapping("/ticket-types")
    @PreAuthorize("hasAuthority('ticket:edit')")
    public R<List<ZzTicketType>> ticketTypes(@RequestParam(required = false) Long spotId) {
        return R.ok(operationService.ticketTypes(spotId));
    }

    @Operation(summary = "时段列表", description = "可按 spotId 与 date 过滤；管理端时段库存表格数据源")
    @GetMapping("/time-slots")
    @PreAuthorize("hasAuthority('slot:edit')")
    public R<List<ZzTimeSlot>> timeSlots(@RequestParam(required = false) Long spotId,
                                         @RequestParam(required = false) String date) {
        return R.ok(operationService.timeSlots(spotId,
                date == null || date.trim().isEmpty() ? null : java.time.LocalDate.parse(date)));
    }

    @Operation(summary = "新增票种", description = "售价不得高于门市价 1.2 倍")
    @PostMapping("/ticket-types")
    @PreAuthorize("hasAuthority('ticket:edit')")
    public R<Void> saveTicket(@Valid @RequestBody Dtos.TicketRequest req) { operationService.saveTicket(req); return R.ok(); }

    @Operation(summary = "新增时段", description = "每日最多 6 个时段，单时段容量 1—5000")
    @PostMapping("/time-slots")
    @PreAuthorize("hasAuthority('slot:edit')")
    public R<Void> saveSlot(@Valid @RequestBody Dtos.SlotRequest req) { operationService.saveSlot(req); return R.ok(); }

    @Operation(summary = "修改时段容量", description = "已售时段不可删；容量不得低于已售数量")
    @PutMapping("/time-slots/{id}")
    @PreAuthorize("hasAuthority('slot:edit')")
    public R<Void> updateSlot(@PathVariable Long id, @Valid @RequestBody Dtos.SlotRequest req) {
        operationService.updateSlot(id, req); return R.ok();
    }

    @Operation(summary = "商户列表")
    @GetMapping("/merchants")
    @PreAuthorize("hasAuthority('merchant:edit')")
    public R<List<ZzMerchant>> merchants() { return R.ok(operationService.merchants()); }

    @Operation(summary = "录入商户")
    @PostMapping("/merchants")
    @PreAuthorize("hasAuthority('merchant:edit')")
    public R<Void> saveMerchant(@Valid @RequestBody Dtos.MerchantRequest req) {
        operationService.saveMerchant(req); return R.ok();
    }

    @Operation(summary = "优惠券列表")
    @GetMapping("/coupons")
    @PreAuthorize("hasAuthority('coupon:edit')")
    public R<List<ZzCoupon>> coupons() { return R.ok(operationService.coupons()); }

    @Operation(summary = "新建优惠券", description = "库存 1—100000，支持满减与折扣")
    @PostMapping("/coupons")
    @PreAuthorize("hasAuthority('coupon:edit')")
    public R<Void> saveCoupon(@Valid @RequestBody Dtos.CouponRequest req) { operationService.saveCoupon(req); return R.ok(); }

    @Operation(summary = "专题列表")
    @GetMapping("/topics")
    @PreAuthorize("hasAuthority('topic:edit')")
    public R<List<ZzTopic>> topics() { return R.ok(operationService.topics()); }

    @Operation(summary = "新建专题", description = "同一时段首页最多 1 个主专题")
    @PostMapping("/topics")
    @PreAuthorize("hasAuthority('topic:edit')")
    public R<Void> saveTopic(@Valid @RequestBody Dtos.TopicRequest req) { operationService.saveTopic(req); return R.ok(); }

    @Operation(summary = "用户与权限")
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('user:edit')")
    public R<List<SysUser>> users() { return R.ok(operationService.users()); }

    @Operation(summary = "新增管理员", description = "须二次确认（前端确认弹窗），并记录操作日志")
    @PostMapping("/users")
    @PreAuthorize("hasAuthority('user:edit')")
    public R<Void> saveUser(@RequestParam String username, @RequestParam String password,
                            @RequestParam Integer userType, @RequestParam(required = false) Long roleId) {
        operationService.saveUser(username, password, userType, roleId); return R.ok();
    }

    @Operation(summary = "删除管理员", description = "删除自身账号拒绝")
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('user:edit')")
    public R<Void> deleteUser(@PathVariable Long id) { operationService.deleteUser(id); return R.ok(); }

    @Operation(summary = "操作日志", description = "保留 180 天，含操作人、IP、接口、入参摘要、结果与耗时")
    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<List<SysOperLog>> logs() { return R.ok(operationService.logs()); }

    @Operation(summary = "发送站内信", description = "单向通知，不做即时通讯")
    @PostMapping("/messages")
    @PreAuthorize("hasAuthority('analytics:view')")
    public R<Void> message(@RequestParam Long userId, @RequestParam String type,
                           @RequestParam String title, @RequestParam String content) {
        operationService.sendMessage(userId, type, title, content); return R.ok();
    }
}
