package com.zhuzhou.yun.web.controller;

import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证", description = "登录、刷新令牌、退出登录与个人资料")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "账号密码登录", description = "示例：{\"username\":\"tourist\",\"password\":\"123456\"}，返回双令牌")
    @PostMapping("/login")
    public R<Object> login(@Valid @RequestBody Dtos.LoginRequest req) { return R.ok(authService.login(req)); }

    @Operation(summary = "游客注册", description = "只需用户名、密码、确认密码、手机号，注册成功直接返回双令牌")
    @PostMapping("/register")
    public R<Object> register(@Valid @RequestBody Dtos.RegisterRequest req) {
        return R.ok(authService.register(req));
    }

    @Operation(summary = "刷新令牌", description = "用 7 天有效的刷新令牌换取 2 小时访问令牌")
    @PostMapping("/refresh")
    public R<Object> refresh(@Valid @RequestBody Dtos.RefreshRequest req) { return R.ok(authService.refresh(req)); }

    @Operation(summary = "退出登录", description = "令牌写入 Redis 黑名单，剩余有效期同步")
    @PostMapping("/logout")
    public R<Void> logout(@RequestHeader(value = "Authorization", required = false) String auth) {
        authService.logout(auth); return R.ok();
    }

    @Operation(summary = "当前用户资料", description = "身份证与手机号脱敏返回")
    @GetMapping("/me")
    public R<Object> me() { return R.ok(authService.profile()); }
}
