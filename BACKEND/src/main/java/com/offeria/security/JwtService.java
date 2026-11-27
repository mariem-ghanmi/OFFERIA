package com.offeria.security;

import com.offeria.config.AppProperties;
import com.offeria.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {
    private final SecretKey key;
    private final AppProperties props;

    public JwtService(AppProperties props) {
        this.props = props;
        String secret = props.jwt().secret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("OFFERIA_JWT_SECRET doit contenir au moins 32 caractères (voir BACKEND/.env.example).");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(User user, Long sessionId) {
        Instant now = Instant.now();
        List<String> roles = user.getRoles().stream().map(r -> r.getName()).toList();
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("sid", String.valueOf(sessionId))
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(props.jwt().accessTtlMinutes(), ChronoUnit.MINUTES)))
                .signWith(key)
                .compact();
    }

    /** @throws io.jsonwebtoken.JwtException si le jeton est invalide ou expiré */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public int accessTtlSeconds() { return props.jwt().accessTtlMinutes() * 60; }
}
