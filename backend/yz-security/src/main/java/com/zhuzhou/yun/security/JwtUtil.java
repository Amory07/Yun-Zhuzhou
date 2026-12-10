package com.zhuzhou.yun.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class JwtUtil {
    @Value("${yz.jwt.secret:yun-zhuzhou-local-jwt-secret-key-2026-please-change-me}")
    private String secret;

    @Value("${yz.jwt.access-hours:2}")
    private long accessHours;

    @Value("${yz.jwt.refresh-days:7}")
    private long refreshDays;

    private SecretKey key() {
        String value = System.getenv("YZ_JWT_SECRET");
        if (value == null || value.trim().isEmpty()) value = secret;
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            bytes = padded;
        }
        return Keys.hmacShaKeyFor(bytes);
    }

    public String accessToken(LoginUser user) {
        return build(user, accessHours * 3600_000L, "access");
    }

    public String refreshToken(LoginUser user) {
        return build(user, refreshDays * 24 * 3600_000L, "refresh");
    }

    private String build(LoginUser user, long ttl, String type) {
        long now = System.currentTimeMillis();
        Map<String, Object> claims = Map.of(
                "userId", user.getUserId(),
                "username", user.getUsername(),
                "userType", user.getUserType(),
                "permissions", String.join(",", user.getPermissions()),
                "tokenType", type
        );
        return Jwts.builder()
                .claims(claims)
                .subject(user.getUsername())
                .issuedAt(new Date(now))
                .expiration(new Date(now + ttl))
                .signWith(key())
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
    }

    public LoginUser toLoginUser(Claims claims) {
        String perms = String.valueOf(claims.get("permissions", String.class));
        List<String> list = perms.trim().isEmpty() ? List.of() : java.util.Arrays.stream(perms.split(",")).toList();
        Number uid = (Number) claims.get("userId");
        Number ut = (Number) claims.get("userType");
        return new LoginUser(uid == null ? 0L : uid.longValue(), claims.getSubject(),
                ut == null ? 1 : ut.intValue(), list.stream().collect(Collectors.toList()));
    }

    public long remainingMillis(String token) {
        return parse(token).getExpiration().getTime() - System.currentTimeMillis();
    }
}
