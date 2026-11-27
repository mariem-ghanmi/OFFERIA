package com.offeria.service;

import com.offeria.entity.SecurityEvent;
import com.offeria.enums.SecurityEventSeverity;
import com.offeria.repository.SecurityEventRepository;
import org.springframework.stereotype.Service;

/** Journal de sécurité (module 32). Ne reçoit jamais de mot de passe, de jeton complet ni de donnée sensible. */
@Service
public class SecurityEventService {
    private final SecurityEventRepository repo;

    public SecurityEventService(SecurityEventRepository repo) { this.repo = repo; }

    public void log(Long userId, String type, SecurityEventSeverity severity, String detail, String ip, String userAgent) {
        SecurityEvent e = new SecurityEvent();
        e.setUserId(userId);
        e.setType(type);
        e.setSeverity(severity);
        e.setDetail(cut(detail, 500));
        e.setIpAddress(cut(ip, 64));
        e.setUserAgent(cut(userAgent, 300));
        repo.save(e);
    }

    public void info(Long userId, String type, String detail, ClientInfo c) {
        log(userId, type, SecurityEventSeverity.INFO, detail, c == null ? null : c.ip(), c == null ? null : c.userAgent());
    }

    public void warn(Long userId, String type, String detail, ClientInfo c) {
        log(userId, type, SecurityEventSeverity.WARNING, detail, c == null ? null : c.ip(), c == null ? null : c.userAgent());
    }

    private static String cut(String s, int n) { return s == null ? null : (s.length() > n ? s.substring(0, n) : s); }
}
