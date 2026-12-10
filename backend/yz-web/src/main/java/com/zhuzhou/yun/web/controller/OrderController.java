package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.ZzOrder;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单与支付", description = "分时预约下单、支付、取消、退款与订单状态机")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @Operation(summary = "创建订单", description = "请求头 Idempotency-Key 必填；示例 slotId=1&ticketTypeId=1&quantity=1&visitorName=张游客")
    @PostMapping
    @PreAuthorize("hasAuthority('order:create')")
    public R<Vos.OrderVO> create(@Valid @RequestBody Dtos.OrderCreateRequest req,
                                 @RequestHeader(value = "Idempotency-Key", required = false) String idem) {
        req.setIdempotencyKey(idem);
        return R.ok(orderService.create(req));
    }

    @Operation(summary = "订单列表", description = "游客看本人订单，商户看本商户订单，运营看全市")
    @GetMapping
    @PreAuthorize("hasAuthority('order:view')")
    public R<Object> list(Dtos.PageQuery q, @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) Long merchantId) {
        return R.ok(orderService.listForCurrentVO(q, status, merchantId));
    }

    @Operation(summary = "订单详情", description = "他人订单直接返回 30001")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('order:view')")
    public R<Vos.OrderVO> detail(@PathVariable Long id) {
        ZzOrder o = orderService.get(id);
        Long uid = com.zhuzhou.yun.security.CurrentUser.id();
        if (!uid.equals(o.getUserId()) && !com.zhuzhou.yun.security.CurrentUser.isManager()
                && !(com.zhuzhou.yun.security.CurrentUser.type() == 2 && uid.equals(o.getMerchantId()))) {
            throw new com.zhuzhou.yun.common.BizException(com.zhuzhou.yun.common.ErrorCode.NO_PERMISSION);
        }
        return R.ok(orderService.toVO(o));
    }

    @Operation(summary = "取消未支付订单", description = "回滚 Redis 与数据库库存，状态 0→4")
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('order:cancel')")
    public R<Void> cancel(@PathVariable Long id) {
        Long uid = com.zhuzhou.yun.security.CurrentUser.id();
        ZzOrder o = orderService.get(id);
        if (!uid.equals(o.getUserId()) && !com.zhuzhou.yun.security.CurrentUser.isManager())
            throw new com.zhuzhou.yun.common.BizException(com.zhuzhou.yun.common.ErrorCode.NO_PERMISSION);
        orderService.cancel(id, "用户主动取消");
        return R.ok();
    }

    @Operation(summary = "沙箱支付", description = "状态 0→1，幂等键必填；内置沙箱签名由 /api/v1/pay/sign/{orderNo} 获取")
    @PostMapping("/{id}/pay")
    @PreAuthorize("hasAuthority('order:create')")
    public R<Vos.OrderVO> pay(@PathVariable Long id, @Valid @RequestBody Dtos.PayRequest req,
                              @RequestHeader(value = "Idempotency-Key", required = false) String idem) {
        req.setOrderId(id); req.setIdempotencyKey(idem);
        return R.ok(orderService.pay(req));
    }

    @Operation(summary = "申请退款", description = "未核销且距入园超过 24 小时；状态 1→5")
    @PostMapping("/{id}/refund")
    @PreAuthorize("hasAuthority('refund:apply')")
    public R<Void> refund(@PathVariable Long id, @Valid @RequestBody Dtos.RefundRequest req) {
        req.setOrderId(id);
        orderService.applyRefund(req);
        return R.ok();
    }
}
