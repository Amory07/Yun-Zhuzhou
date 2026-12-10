package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "支付回调", description = "沙箱支付回调与签名获取")
@RestController
@RequestMapping("/api/v1/pay")
@RequiredArgsConstructor
public class PayController {
    private final OrderService orderService;

    @Operation(summary = "支付回调", description = "验签后更新订单状态，幂等键校验；示例 channel=sandbox")
    @PostMapping("/notify/{channel}")
    public R<Object> notify(@PathVariable String channel, @Valid @RequestBody Dtos.PayRequest req,
                            @RequestHeader(value = "Idempotency-Key", required = false) String idem) {
        req.setChannel(3); req.setIdempotencyKey(idem);
        return R.ok(orderService.pay(req));
    }

    @Operation(summary = "获取沙箱签名", description = "示例 orderNo=20261209103000123456")
    @GetMapping("/sign/{orderNo}")
    public R<Map<String, String>> sign(@PathVariable String orderNo) {
        return R.ok(Map.of("sign", orderService.sandboxSign(orderNo)));
    }
}
