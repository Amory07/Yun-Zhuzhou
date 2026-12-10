package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.entity.ZzEventTicket;
import com.zhuzhou.yun.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 株洲特色文体活动：厂BA 篮球锦标赛、湘超联赛 */
@Tag(name = "特色活动", description = "厂BA、湘超的介绍、票种与购票")
@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @Operation(summary = "活动列表", description = "公开接口；含厂BA与湘超，intro 已解析为 summary/detail/images 等字段")
    @GetMapping
    public R<List<Map<String, Object>>> list() {
        return R.ok(eventService.list());
    }

    @Operation(summary = "活动详情", description = "公开接口；含介绍、图片与在售票种")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable Long id) {
        return R.ok(eventService.detail(id));
    }

    @Operation(summary = "活动票种", description = "公开接口；在售票种与余票")
    @GetMapping("/{id}/tickets")
    public R<List<ZzEventTicket>> tickets(@PathVariable Long id) {
        return R.ok(eventService.tickets(id));
    }

    @Operation(summary = "活动购票", description = "沙箱支付前订单，数量留空按 1 张")
    @PostMapping("/orders")
    @PreAuthorize("hasAuthority('order:create')")
    public R<Map<String, Object>> createOrder(@RequestParam Long eventId,
                                              @RequestParam Long ticketId,
                                              @RequestParam(required = false) Integer quantity,
                                              @RequestParam(required = false) String visitorName,
                                              @RequestParam(required = false) String visitorIdCard,
                                              @RequestParam(required = false) String visitorPhone) {
        return R.ok(eventService.createOrder(eventId, ticketId, quantity, visitorName, visitorIdCard, visitorPhone));
    }

    @Operation(summary = "活动订单支付", description = "沙箱支付，状态 0→1")
    @PostMapping("/orders/{id}/pay")
    @PreAuthorize("hasAuthority('order:create')")
    public R<Map<String, Object>> pay(@PathVariable Long id) {
        return R.ok(eventService.pay(id));
    }

    @Operation(summary = "取消活动订单", description = "仅未支付订单可取消并回滚库存")
    @PostMapping("/orders/{id}/cancel")
    @PreAuthorize("hasAuthority('order:create')")
    public R<Map<String, Object>> cancel(@PathVariable Long id) {
        return R.ok(eventService.cancel(id));
    }

    @Operation(summary = "我的活动订单")
    @GetMapping("/orders")
    @PreAuthorize("hasAuthority('order:view')")
    public R<List<Map<String, Object>>> myOrders() {
        return R.ok(eventService.myOrders());
    }

    @Operation(summary = "管理端活动订单", description = "管理员查看全部厂BA/湘超订单")
    @GetMapping("/admin/orders")
    @PreAuthorize("hasAuthority('event:edit')")
    public R<List<Map<String, Object>>> adminOrders() {
        return R.ok(eventService.allOrders());
    }
}
