package com.zhuzhou.yun.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhuzhou.yun.common.*;
import com.zhuzhou.yun.domain.dto.Dtos;
import com.zhuzhou.yun.domain.entity.*;
import com.zhuzhou.yun.domain.mapper.*;
import com.zhuzhou.yun.domain.vo.Vos;
import com.zhuzhou.yun.security.CurrentUser;
import com.zhuzhou.yun.security.JwtUtil;
import com.zhuzhou.yun.security.LoginUser;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysPermissionMapper permissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redis;

    @Transactional
    public Vos.LoginVO login(Dtos.LoginRequest req) {
        String lockKey = "auth:lock:" + req.getUsername();
        String locked = redis.opsForValue().get(lockKey);
        if (locked != null) throw new BizException(ErrorCode.LOGIN_FAILED, "账号已锁定，请 10 分钟后重试");

        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername()).last("limit 1"));
        if (user == null || req.getPassword() == null
                || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            String key = "auth:fail:" + req.getUsername();
            Long fails = redis.opsForValue().increment(key);
            redis.expire(key, 10, TimeUnit.MINUTES);
            if (fails != null && fails >= 5) {
                redis.opsForValue().set(lockKey, "1", 10, TimeUnit.MINUTES);
                redis.delete(key);
            }
            throw new BizException(ErrorCode.LOGIN_FAILED);
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new BizException(ErrorCode.LOGIN_FAILED, "账号已禁用");
        }
        redis.delete("auth:fail:" + req.getUsername());
        LoginUser loginUser = buildLoginUser(user);
        user.setLastLoginTime(java.time.LocalDateTime.now());
        userMapper.updateById(user);
        return tokens(loginUser);
    }

    /** 注册：用户名、密码、手机号均可自由填写（含留空），注册成功直接签发令牌并绑定游客角色。 */
    @Transactional
    public Vos.LoginVO register(Dtos.RegisterRequest req) {
        // 测试场景下允许任意输入：空用户名/空密码/空手机号用安全默认值兜底，避免 NPE 或 500
        String username = req.getUsername() == null || req.getUsername().trim().isEmpty()
                ? "user" + System.currentTimeMillis() : req.getUsername().trim();
        String password = req.getPassword() == null ? "" : req.getPassword();
        String phone = req.getPhone() == null ? "" : req.getPhone().trim();
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.PARAM_INVALID, "用户名已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(CryptoUtil.encrypt(phone));
        user.setRealName(username);
        user.setUserType(1);
        user.setStatus(1);
        user.setPointBalance(0);
        user.setMemberLevel(1);
        userMapper.insert(user);

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(1L);
        userRoleMapper.insert(userRole);

        return tokens(buildLoginUser(user));
    }

    public Vos.LoginVO refresh(Dtos.RefreshRequest req) {
        Claims claims;
        try {
            claims = jwtUtil.parse(req.getRefreshToken());
        } catch (Exception e) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }
        if (!"refresh".equals(claims.get("tokenType", String.class))) {
            throw new BizException(ErrorCode.TOKEN_INVALID, "刷新令牌类型错误");
        }
        if (Boolean.TRUE.equals(redis.hasKey(AppConstants.REDIS_TOKEN_BLACKLIST + req.getRefreshToken()))) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }
        SysUser user = userMapper.selectById(((Number) claims.get("userId")).longValue());
        if (user == null || user.getStatus() != 1) throw new BizException(ErrorCode.TOKEN_INVALID);
        return tokens(buildLoginUser(user));
    }

    /** 退出登录：令牌写入 Redis 黑名单，剩余有效期同步。 */
    public void logout(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) return;
        blacklist(authorization.substring(7));
    }

    private void blacklist(String token) {
        long ttl = Math.max(1000, jwtUtil.remainingMillis(token));
        redis.opsForValue().set(AppConstants.REDIS_TOKEN_BLACKLIST + token, "1", ttl, TimeUnit.MILLISECONDS);
    }

    private Vos.LoginVO tokens(LoginUser user) {
        Vos.LoginVO vo = new Vos.LoginVO();
        vo.setAccessToken(jwtUtil.accessToken(user));
        vo.setRefreshToken(jwtUtil.refreshToken(user));
        vo.setUserType(user.getUserType());
        SysUser u = userMapper.selectById(user.getUserId());
        vo.setRealName(u == null ? user.getUsername() : u.getRealName());
        vo.setPermissions(user.getPermissions());
        return vo;
    }

    public LoginUser buildLoginUser(SysUser user) {
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, user.getId()))
                .stream().map(SysUserRole::getRoleId).toList();
        List<Long> permissionIds = roleIds.isEmpty() ? List.of() : rolePermissionMapper.selectList(
                        new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds))
                .stream().map(SysRolePermission::getPermissionId).distinct().toList();
        List<String> permissions = permissionIds.isEmpty() ? List.of() : permissionMapper.selectList(
                        new LambdaQueryWrapper<SysPermission>().in(SysPermission::getId, permissionIds))
                .stream().map(SysPermission::getPermissionCode).collect(Collectors.toList());
        return new LoginUser(user.getId(), user.getUsername(), user.getUserType(), permissions);
    }

    public Object profile() {
        LoginUser current = CurrentUser.get();
        SysUser user = userMapper.selectById(current.getUserId());
        if (user == null) throw new BizException(ErrorCode.TOKEN_INVALID);
        user.setPassword(null);
        user.setIdCard(user.getIdCard() == null ? null : CryptoUtil.mask(user.getIdCard(), true));
        user.setPhone(user.getPhone() == null ? null : CryptoUtil.mask(user.getPhone(), false));
        return user;
    }
}
