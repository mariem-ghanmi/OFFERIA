package com.offeria.security;

import com.offeria.config.AppProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Limitation de débit par adresse IP (fenêtre fixe d'une minute, en mémoire). Quotas plus stricts sur l'authentification. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> STRICT = Set.of("/api/auth/login", "/api/auth/register", "/api/auth/forgot-password",
            "/api/auth/reset-password", "/api/auth/resend-verification", "/api/auth/verify-email");

    private final int general;
    private final int strict;
    private final ConcurrentHashMap<String, long[]> windows = new ConcurrentHashMap<>();

    public RateLimitFilter(AppProperties props) {
        this.general = props.security().rateLimitPerMinute();
        this.strict = props.security().authRateLimitPerMinute();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        return !req.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        boolean isStrict = STRICT.contains(req.getRequestURI()) && "POST".equals(req.getMethod());
        String key = (isStrict ? "S|" : "G|") + req.getRemoteAddr();
        int limit = isStrict ? strict : general;
        long now = System.currentTimeMillis();
        if (windows.size() > 20000) windows.entrySet().removeIf(e -> now - e.getValue()[0] > 60_000);
        long[] w = windows.compute(key, (k, v) -> {
            if (v == null || now - v[0] >= 60_000) return new long[]{now, 1};
            v[1]++;
            return v;
        });
        if (w[1] > limit) {
            res.setStatus(429);
            res.setContentType("application/json;charset=UTF-8");
            res.setHeader("Retry-After", "60");
            res.getOutputStream().write(("{\"status\":429,\"code\":\"RATE_LIMITED\",\"message\":\"Trop de requêtes, réessayez dans une minute.\"}")
                    .getBytes(StandardCharsets.UTF_8));
            return;
        }
        chain.doFilter(req, res);
    }
}
