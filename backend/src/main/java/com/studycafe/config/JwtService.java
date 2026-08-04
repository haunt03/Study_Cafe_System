package com.studycafe.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;

/** Tạo và xác thực JWT access/refresh token. */
@Service
public class JwtService {
    private final SecretKey key;
    private final long accessMinutes;
    private final long refreshDays;

    public JwtService(@Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-minutes}") long accessMinutes,
            @Value("${app.jwt.refresh-token-days}") long refreshDays) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessMinutes = accessMinutes;
        this.refreshDays = refreshDays;
    }

    /** Access token kèm email (sub), userId và roles. */
    public String accessToken(String subject, Long userId, List<String> roles) {
        return token(subject, userId, roles, Duration.ofMinutes(accessMinutes));
    }

    /** Refresh token chỉ dùng để cấp lại access token. */
    public String refreshToken(String subject, Long userId) {
        return token(subject, userId, List.of(), Duration.ofDays(refreshDays));
    }

    private String token(String subject, Long userId, List<String> roles, Duration ttl) {
        return Jwts.builder()
                .subject(subject)
                .claim("uid", userId)
                .claim("roles", roles)
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(ttl)))
                .signWith(key)
                .compact();
    }

    /** Parse và verify chữ ký JWT. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
