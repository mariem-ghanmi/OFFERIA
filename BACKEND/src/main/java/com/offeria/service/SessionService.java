package com.offeria.service;

import com.offeria.config.AppProperties;
import com.offeria.entity.RefreshToken;
import com.offeria.entity.User;
import com.offeria.entity.UserSession;
import com.offeria.repository.RefreshTokenRepository;
import com.offeria.repository.UserSessionRepository;
import com.offeria.util.TokenUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class SessionService {
    private final UserSessionRepository sessions;
    private final RefreshTokenRepository tokens;
    private final AppProperties props;

    public SessionService(UserSessionRepository sessions, RefreshTokenRepository tokens, AppProperties props) {
        this.sessions = sessions;
        this.tokens = tokens;
        this.props = props;
    }

    public static String deviceHash(String userAgent) {
        return TokenUtil.sha256Hex(userAgent == null ? "unknown" : userAgent);
    }

    @Transactional
    public UserSession create(User u, ClientInfo c) {
        UserSession s = new UserSession();
        s.setUserId(u.getId());
        s.setSessionKey(TokenUtil.randomToken(32));
        s.setUserAgent(c.userAgent() == null ? null : c.userAgent().substring(0, Math.min(300, c.userAgent().length())));
        s.setIpAddress(c.ip());
        s.setDeviceHash(deviceHash(c.userAgent()));
        s.setLastActiveAt(LocalDateTime.now());
        s.setExpiresAt(LocalDateTime.now().plusDays(props.jwt().refreshTtlDays()));
        return sessions.save(s);
    }

    /** Crée un Refresh Token opaque (seul son hash SHA-256 est stocké) et le renvoie en clair une seule fois. */
    @Transactional
    public String issueRefresh(User u, UserSession s, RefreshToken previous) {
        String raw = TokenUtil.randomToken(48);
        RefreshToken t = new RefreshToken();
        t.setUserId(u.getId());
        t.setSessionId(s.getId());
        t.setTokenHash(TokenUtil.sha256Hex(raw));
        t.setExpiresAt(LocalDateTime.now().plusDays(props.jwt().refreshTtlDays()));
        t = tokens.save(t);
        if (previous != null) {
            previous.setUsedAt(LocalDateTime.now());
            previous.setReplacedBy(t.getId());
            tokens.save(previous);
        }
        return raw;
    }

    @Transactional
    public void revoke(UserSession s, String reason) {
        LocalDateTime now = LocalDateTime.now();
        if (s.getRevokedAt() == null) {
            s.setRevokedAt(now);
            s.setRevokedReason(reason);
            sessions.save(s);
        }
        tokens.revokeBySession(s.getId(), now);
    }

    @Transactional
    public void revokeAll(Long userId, Long exceptSessionId, String reason) {
        LocalDateTime now = LocalDateTime.now();
        long except = exceptSessionId == null ? -1L : exceptSessionId;
        sessions.revokeAllExcept(userId, except, now, reason);
        tokens.revokeAllExcept(userId, except, now);
    }
}
