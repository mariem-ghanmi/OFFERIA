package com.offeria.security;

import com.offeria.entity.User;
import com.offeria.entity.UserSession;
import com.offeria.enums.UserStatus;
import com.offeria.repository.UserRepository;
import com.offeria.repository.UserSessionRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Valide le JWT d'accès, puis revérifie en base que la session n'est pas révoquée et que le compte est actif :
 * une session révoquée ou un compte suspendu cessent immédiatement d'être utilisables.
 */
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserRepository users;
    private final UserSessionRepository sessions;

    public JwtAuthFilter(JwtService jwt, UserRepository users, UserSessionRepository sessions) {
        this.jwt = jwt;
        this.users = users;
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ") && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims c = jwt.parse(h.substring(7).trim());
                Long uid = Long.valueOf(c.getSubject());
                Long sid = Long.valueOf(c.get("sid", String.class));
                UserSession s = sessions.findById(sid).orElse(null);
                LocalDateTime now = LocalDateTime.now();
                if (s != null && s.getUserId().equals(uid) && s.getRevokedAt() == null && s.getExpiresAt().isAfter(now)) {
                    User u = users.findById(uid).orElse(null);
                    if (u != null && u.getStatus() == UserStatus.ACTIVE) {
                        Set<String> roles = u.getRoles().stream().map(r -> r.getName()).collect(Collectors.toSet());
                        AuthUser principal = new AuthUser(u.getId(), u.getEmail(), roles, sid);
                        var auth = new UsernamePasswordAuthenticationToken(principal, null,
                                roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList());
                        SecurityContextHolder.getContext().setAuthentication(auth);
                        if (s.getLastActiveAt() == null || s.getLastActiveAt().isBefore(now.minusMinutes(5))) {
                            s.setLastActiveAt(now);
                            sessions.save(s);
                        }
                    }
                }
            } catch (JwtException | IllegalArgumentException | NullPointerException e) {
                // jeton invalide : la requête reste anonyme et sera refusée si la ressource est protégée
            }
        }
        chain.doFilter(req, res);
    }
}
