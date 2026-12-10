package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.ZzVerifyRecord;
import com.zhuzhou.yun.service.VerifyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "核销", description = "扫码或手工输入核销码，成功与失败均留痕")
@RestController
@RequestMapping("/api/v1/verify")
@RequiredArgsConstructor
public class VerifyController {
    private final VerifyService verifyService;

    @Operation(summary = "扫码核销", description = "请求头 Idempotency-Key 必填；示例 qrCode=ABCDEFGH12345678")
    @PostMapping("/scan")
    @PreAuthorize("hasAuthority('verify:scan')")
    public R<Map<String, Object>> scan(@Valid @RequestBody Dtos.VerifyRequest req,
                                       @RequestHeader(value = "Idempotency-Key", required = false) String idem) {
        req.setIdempotencyKey(idem);
        return R.ok(verifyService.scan(req));
    }

    @Operation(summary = "核销记录", description = "按订单查询成功与失败记录")
    @GetMapping("/records")
    @PreAuthorize("hasAuthority('verify:scan')")
    public R<List<ZzVerifyRecord>> records(@RequestParam(required = false) Long orderId) {
        return R.ok(verifyService.records(orderId));
    }
}
