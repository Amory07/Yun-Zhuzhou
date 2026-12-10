package com.zhuzhou.yun.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhuzhou.yun.common.AppConstants;
import com.zhuzhou.yun.common.ErrorCode;
import com.zhuzhou.yun.common.R;
import com.zhuzhou.yun.common.TraceContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                if (Boolean.TRUE.equals(redis.hasKey(AppConstants.REDIS_TOKEN_BLACKLIST + token))) {
                    throw new IllegalArgumentException("token blacklisted");
                }
                Claims claims = jwtUtil.parse(token);
                LoginUser user = jwtUtil.toLoginUser(claims);
                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(user, null, user.authorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                response.setStatus(ErrorCode.TOKEN_INVALID.getHttpStatus());
                response.setContentType("application/json;charset=UTF-8");
                response.getOutputStream().write(objectMapper.writeValueAsBytes(
                        R.fail(ErrorCode.TOKEN_INVALID, "令牌失效或过期，请重新登录")));
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
