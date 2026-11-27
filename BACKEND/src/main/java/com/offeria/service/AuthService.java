package com.offeria.service;

import com.offeria.config.AppProperties;
import com.offeria.dto.auth.AuthDtos.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.JwtService;
import com.offeria.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Optional;

/** Inscription, connexion (verrouillage, 2FA), Refresh Tokens avec rotation, réinitialisation de mot de passe. */
@Service
public class AuthService {

    public record AuthResult(AuthResponse body, String refreshToken) {}

    private final UserRepository users;
    private final RoleRepository roles;
    private final UserProfileRepository profiles;
    private final OneTimeTokenRepository oneTime;
    private final UserVerificationRepository verifications;
    private final ConsentRecordRepository consents;
    private final UserSessionRepository sessionRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AppProperties props;
    private final SessionService sessions;
    private final TwoFactorService twoFactor;
    private final SecurityEventService events;
    private final SuspiciousActivityService suspicious;
    private final NotificationService notifications;
    private final MailService mail;
    private final UserService userService;
    private final LoyaltyService loyalty;
    private final SettingService settings;
    private final SecurityEventRepository eventRepo;
    private final String dummyHash;

    public AuthService(UserRepository users, RoleRepository roles, UserProfileRepository profiles, OneTimeTokenRepository oneTime,
                       UserVerificationRepository verifications, ConsentRecordRepository consents, UserSessionRepository sessionRepo,
                       RefreshTokenRepository refreshRepo, PasswordEncoder encoder, JwtService jwt, AppProperties props,
                       SessionService sessions, TwoFactorService twoFactor, SecurityEventService events,
                       SuspiciousActivityService suspicious, NotificationService notifications, MailService mail,
                       UserService userService, LoyaltyService loyalty, SettingService settings, SecurityEventRepository eventRepo) {
        this.users = users;
        this.roles = roles;
        this.profiles = profiles;
        this.oneTime = oneTime;
        this.verifications = verifications;
        this.consents = consents;
        this.sessionRepo = sessionRepo;
        this.refreshRepo = refreshRepo;
        this.encoder = encoder;
        this.jwt = jwt;
        this.props = props;
        this.sessions = sessions;
        this.twoFactor = twoFactor;
        this.events = events;
        this.suspicious = suspicious;
        this.notifications = notifications;
        this.mail = mail;
        this.userService = userService;
        this.loyalty = loyalty;
        this.settings = settings;
        this.eventRepo = eventRepo;
        this.dummyHash = encoder.encode("offeria-dummy-password-for-timing");
    }

    private static ApiException invalidCredentials() {
        return ApiException.unauthorized("Identifiants invalides ou compte temporairement indisponible.");
    }

    // ------------------------------------------------------------------ inscription
    @Transactional
    public void register(RegisterRequest r, ClientInfo c) {
        String email = r.email().trim().toLowerCase();
        PasswordPolicy.check(r.password(), email).ifPresent(m -> { throw ApiException.badRequest(m); });
        String phone = null;
        if (r.phone() != null && !r.phone().isBlank()) {
            phone = PhoneUtil.normalizeTn(r.phone());
            if (phone == null) throw ApiException.badRequest("Numéro de téléphone tunisien invalide (8 chiffres).");
        }
        Optional<User> existing = users.findByEmailIgnoreCase(email);
        if (existing.isPresent()) {
            // Réponse identique côté API : on ne révèle pas qu'un compte existe ; le titulaire est prévenu par e-mail.
            mail.send(email, "OFFERIA : tentative d'inscription",
                    "Une inscription a été tentée avec votre adresse. Si c'était vous, connectez-vous ou utilisez « Mot de passe oublié ».", false);
            return;
        }
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setFirstName(r.firstName().trim());
        u.setLastName(r.lastName().trim());
        u.setPhone(phone);
        u.setStatus(UserStatus.ACTIVE);
        u.getRoles().add(roles.findByName("USER").orElseThrow(() -> new IllegalStateException("Rôle USER manquant (migration V2).")));
        u = users.save(u);
        UserProfile p = new UserProfile();
        p.setUserId(u.getId());
        profiles.save(p);
        saveConsent(u.getId(), "TERMS", true, c);
        saveConsent(u.getId(), "MARKETING", r.marketingConsent(), c);
        sendVerificationEmail(u);
        events.info(u.getId(), "REGISTER", "Nouveau compte", c);
    }

    private void saveConsent(Long userId, String type, boolean granted, ClientInfo c) {
        ConsentRecord cr = new ConsentRecord();
        cr.setUserId(userId);
        cr.setConsentType(type);
        cr.setGranted(granted);
        cr.setVersion("2026-11");
        cr.setIpAddress(c.ip());
        consents.save(cr);
    }

    private void sendVerificationEmail(User u) {
        String raw = TokenUtil.randomToken(32);
        OneTimeToken t = new OneTimeToken();
        t.setUserId(u.getId());
        t.setPurpose(OneTimeTokenPurpose.EMAIL_VERIFY);
        t.setTokenHash(TokenUtil.sha256Hex(raw));
        t.setExpiresAt(LocalDateTime.now().plusHours(24));
        oneTime.save(t);
        mail.send(u.getEmail(), "Confirmez votre adresse e-mail OFFERIA",
                "Bonjour " + u.getFirstName() + ",\n\nConfirmez votre adresse e-mail (valable 24 h) :\n"
                        + props.frontendUrl() + "/verify-email?token=" + raw + "\n", true);
    }

    @Transactional
    public void resendVerification(String email) {
        users.findByEmailIgnoreCase(email.trim().toLowerCase()).ifPresent(u -> {
            if (!u.isEmailVerified() && u.getStatus() == UserStatus.ACTIVE
                    && oneTime.countByUserIdAndPurposeAndCreatedAtAfter(u.getId(), OneTimeTokenPurpose.EMAIL_VERIFY, LocalDateTime.now().minusHours(1)) < 3) {
                sendVerificationEmail(u);
            }
        });
    }

    @Transactional
    public void verifyEmail(String raw) {
        OneTimeToken t = validToken(raw, OneTimeTokenPurpose.EMAIL_VERIFY);
        User u = users.findById(t.getUserId()).orElseThrow(() -> ApiException.badRequest("Lien invalide ou expiré."));
        t.setUsedAt(LocalDateTime.now());
        oneTime.save(t);
        if (!u.isEmailVerified()) {
            u.setEmailVerified(true);
            users.save(u);
            UserVerification v = new UserVerification();
            v.setUserId(u.getId());
            v.setType(UserVerificationType.EMAIL);
            v.setStatus(UserVerificationStatus.APPROVED);
            v.setReviewedAt(LocalDateTime.now());
            verifications.save(v);
            loyalty.award(u.getId(), settings.getInt("loyalty.points.signup", 20), "Bienvenue : e-mail confirmé", "SIGNUP", String.valueOf(u.getId()));
        }
        events.info(u.getId(), "EMAIL_VERIFIED", null, null);
    }

    private OneTimeToken validToken(String raw, OneTimeTokenPurpose purpose) {
        OneTimeToken t = oneTime.findByTokenHashAndPurpose(TokenUtil.sha256Hex(raw), purpose).orElse(null);
        if (t == null || t.getUsedAt() != null || t.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("Lien invalide ou expiré.");
        }
        return t;
    }

    // ------------------------------------------------------------------ connexion
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResult login(LoginRequest r, ClientInfo c) {
        String email = r.email().trim().toLowerCase();
        User u = users.findByEmailIgnoreCase(email).orElse(null);
        LocalDateTime now = LocalDateTime.now();
        if (u == null) {
            encoder.matches(r.password(), dummyHash); // égalise le temps de réponse
            events.warn(null, "LOGIN_FAILED", "Compte inconnu", c);
            trackIpFailures(c);
            throw invalidCredentials();
        }
        if (u.getLockedUntil() != null && u.getLockedUntil().isAfter(now)) {
            events.warn(u.getId(), "LOGIN_BLOCKED", "Tentative pendant le verrouillage", c);
            throw invalidCredentials();
        }
        if (u.getStatus() != UserStatus.ACTIVE) {
            encoder.matches(r.password(), dummyHash);
            events.warn(u.getId(), "LOGIN_REFUSED", "Compte " + u.getStatus(), c);
            throw invalidCredentials();
        }
        if (!encoder.matches(r.password(), u.getPasswordHash())) {
            registerFailure(u, c, "Mot de passe incorrect");
            throw invalidCredentials();
        }
        boolean tf = twoFactor.isEnabled(u.getId());
        if (tf) {
            boolean hasTotp = r.totpCode() != null && !r.totpCode().isBlank();
            boolean hasRecovery = r.recoveryCode() != null && !r.recoveryCode().isBlank();
            if (!hasTotp && !hasRecovery) {
                return new AuthResult(new AuthResponse(null, 0, null, true), null);
            }
            boolean ok = hasTotp ? twoFactor.verifyTotp(u.getId(), r.totpCode().trim()) : twoFactor.consumeRecoveryCode(u.getId(), r.recoveryCode());
            if (!ok) {
                registerFailure(u, c, "Code 2FA invalide");
                throw ApiException.unauthorized("Code de vérification invalide.");
            }
            if (!hasTotp) events.warn(u.getId(), "RECOVERY_CODE_USED", "Un code de récupération a été utilisé", c);
        }
        u.setFailedLoginCount(0);
        u.setLockedUntil(null);
        u.setLastLoginAt(now);
        users.save(u);
        return openSession(u, c);
    }

    private AuthResult openSession(User u, ClientInfo c) {
        String hash = SessionService.deviceHash(c.userAgent());
        boolean hadAny = sessionRepo.existsByUserId(u.getId());
        boolean knownDevice = sessionRepo.existsByUserIdAndDeviceHash(u.getId(), hash);
        String lastIp = sessionRepo.findFirstByUserIdOrderByCreatedAtDesc(u.getId()).map(UserSession::getIpAddress).orElse(null);
        UserSession s = sessions.create(u, c);
        String refresh = sessions.issueRefresh(u, s, null);
        events.info(u.getId(), "LOGIN_SUCCESS", null, c);
        if (hadAny && !knownDevice) {
            events.warn(u.getId(), "NEW_DEVICE_LOGIN", "Connexion depuis un nouvel appareil ou navigateur", c);
            notifications.notify(u.getId(), NotificationType.NEW_LOGIN, "Nouvelle connexion",
                    "Connexion depuis un nouvel appareil ou navigateur. Si ce n'est pas vous, changez votre mot de passe.", "/account/security");
            if (lastIp != null && c.ip() != null && !lastIp.equals(c.ip())) {
                events.warn(u.getId(), "UNUSUAL_LOGIN", "Nouvel appareil et nouvelle adresse IP", c);
                notifications.notify(u.getId(), NotificationType.UNUSUAL_LOGIN, "Connexion inhabituelle",
                        "Nouvelle adresse IP et nouvel appareil détectés. Vérifiez vos sessions.", "/account/sessions");
            }
        }
        long active = sessionRepo.countByUserIdAndRevokedAtIsNullAndExpiresAtAfter(u.getId(), LocalDateTime.now());
        if (active > settings.getInt("security.max-active-sessions", 10)) {
            suspicious.flag(u.getId(), "MANY_ACTIVE_SESSIONS", active + " sessions actives simultanées", 1);
        }
        return new AuthResult(new AuthResponse(jwt.createAccessToken(u, s.getId()), jwt.accessTtlSeconds(), userService.toDto(u), false), refresh);
    }

    private void registerFailure(User u, ClientInfo c, String detail) {
        int n = u.getFailedLoginCount() + 1;
        u.setFailedLoginCount(n);
        events.warn(u.getId(), "LOGIN_FAILED", detail, c);
        int max = settings.getInt("security.max-failed-logins", props.security().maxFailedLogins());
        if (n >= max) {
            int lock = settings.getInt("security.lock-minutes", props.security().lockMinutes());
            u.setLockedUntil(LocalDateTime.now().plusMinutes(lock));
            u.setFailedLoginCount(0);
            events.log(u.getId(), "ACCOUNT_LOCKED", SecurityEventSeverity.CRITICAL, "Verrouillage temporaire de " + lock + " min", c.ip(), c.userAgent());
            suspicious.flag(u.getId(), "LOGIN_FAILURES", n + " échecs de connexion consécutifs", 3);
        }
        users.save(u);
        trackIpFailures(c);
    }

    private void trackIpFailures(ClientInfo c) {
        if (c.ip() == null) return;
        long n = eventRepo.countByIpAddressAndTypeAndCreatedAtAfter(c.ip(), "LOGIN_FAILED", LocalDateTime.now().minusMinutes(15));
        if (n >= settings.getInt("security.ip-failure-threshold", 20)) {
            suspicious.flag(null, "IP_LOGIN_FAILURES", n + " échecs de connexion en 15 min depuis l'IP " + c.ip(), 2);
        }
    }

    // ------------------------------------------------------------------ Refresh Token (rotation + détection de réutilisation)
    @Transactional(noRollbackFor = ApiException.class)
    public AuthResult refresh(String raw, ClientInfo c) {
        if (raw == null || raw.isBlank()) throw ApiException.unauthorized("Session expirée.");
        RefreshToken t = refreshRepo.findByTokenHash(TokenUtil.sha256Hex(raw)).orElse(null);
        LocalDateTime now = LocalDateTime.now();
        if (t == null || t.getRevokedAt() != null || t.getExpiresAt().isBefore(now)) throw ApiException.unauthorized("Session expirée.");
        UserSession s = sessionRepo.findById(t.getSessionId()).orElse(null);
        if (s == null || s.getRevokedAt() != null || s.getExpiresAt().isBefore(now)) throw ApiException.unauthorized("Session expirée.");
        if (t.getUsedAt() != null) {
            if (t.getUsedAt().isAfter(now.minusSeconds(10))) throw ApiException.unauthorized("Session expirée."); // requêtes concurrentes légitimes
            sessions.revoke(s, "REFRESH_TOKEN_REUSE");
            events.log(t.getUserId(), "REFRESH_REUSE", SecurityEventSeverity.CRITICAL, "Réutilisation d'un Refresh Token : session révoquée", c.ip(), c.userAgent());
            suspicious.flag(t.getUserId(), "REFRESH_TOKEN_REUSE", "Réutilisation d'un Refresh Token déjà consommé", 3);
            throw ApiException.unauthorized("Session expirée.");
        }
        User u = users.findById(t.getUserId()).orElse(null);
        if (u == null || u.getStatus() != UserStatus.ACTIVE) throw ApiException.unauthorized("Session expirée.");
        String newRaw = sessions.issueRefresh(u, s, t);
        s.setLastActiveAt(now);
        s.setExpiresAt(now.plusDays(props.jwt().refreshTtlDays()));
        sessionRepo.save(s);
        return new AuthResult(new AuthResponse(jwt.createAccessToken(u, s.getId()), jwt.accessTtlSeconds(), userService.toDto(u), false), newRaw);
    }

    @Transactional
    public void logout(String rawRefresh, Long sessionIdFromAccessToken, ClientInfo c) {
        UserSession s = null;
        if (rawRefresh != null && !rawRefresh.isBlank()) {
            s = refreshRepo.findByTokenHash(TokenUtil.sha256Hex(rawRefresh)).flatMap(t -> sessionRepo.findById(t.getSessionId())).orElse(null);
        }
        if (s == null && sessionIdFromAccessToken != null) s = sessionRepo.findById(sessionIdFromAccessToken).orElse(null);
        if (s != null) {
            sessions.revoke(s, "LOGOUT");
            events.info(s.getUserId(), "LOGOUT", null, c);
        }
    }

    @Transactional
    public void logoutAll(Long userId, ClientInfo c) {
        sessions.revokeAll(userId, null, "LOGOUT_ALL");
        events.info(userId, "LOGOUT_ALL", "Toutes les sessions ont été fermées", c);
    }

    // ------------------------------------------------------------------ mots de passe
    @Transactional
    public void changePassword(Long userId, Long currentSessionId, ChangePasswordRequest r, ClientInfo c) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("Compte"));
        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) {
            events.warn(userId, "PASSWORD_CHANGE_FAILED", "Mot de passe actuel incorrect", c);
            throw ApiException.badRequest("Le mot de passe actuel est incorrect.");
        }
        PasswordPolicy.check(r.newPassword(), u.getEmail()).ifPresent(m -> { throw ApiException.badRequest(m); });
        if (encoder.matches(r.newPassword(), u.getPasswordHash())) throw ApiException.badRequest("Le nouveau mot de passe doit être différent de l'ancien.");
        u.setPasswordHash(encoder.encode(r.newPassword()));
        users.save(u);
        sessions.revokeAll(userId, currentSessionId, "PASSWORD_CHANGED");
        events.info(userId, "PASSWORD_CHANGED", "Les autres sessions ont été fermées", c);
        notifications.notify(userId, NotificationType.SECURITY_CHANGE, "Mot de passe modifié", "Votre mot de passe a été changé.", "/account/security");
        mail.send(u.getEmail(), "OFFERIA : votre mot de passe a été modifié", "Si ce n'était pas vous, réinitialisez votre mot de passe immédiatement.", false);
    }

    @Transactional
    public void forgotPassword(String email, ClientInfo c) {
        users.findByEmailIgnoreCase(email.trim().toLowerCase()).ifPresent(u -> {
            if (u.getStatus() != UserStatus.ACTIVE) return;
            if (oneTime.countByUserIdAndPurposeAndCreatedAtAfter(u.getId(), OneTimeTokenPurpose.PASSWORD_RESET, LocalDateTime.now().minusHours(1)) >= 3) return;
            String raw = TokenUtil.randomToken(32);
            OneTimeToken t = new OneTimeToken();
            t.setUserId(u.getId());
            t.setPurpose(OneTimeTokenPurpose.PASSWORD_RESET);
            t.setTokenHash(TokenUtil.sha256Hex(raw));
            t.setExpiresAt(LocalDateTime.now().plusHours(1));
            oneTime.save(t);
            events.info(u.getId(), "PASSWORD_RESET_REQUESTED", null, c);
            mail.send(u.getEmail(), "Réinitialisation de votre mot de passe OFFERIA",
                    "Pour choisir un nouveau mot de passe (lien valable 1 h) :\n" + props.frontendUrl() + "/reset-password?token=" + raw
                            + "\n\nSi vous n'êtes pas à l'origine de cette demande, ignorez ce message.", true);
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest r, ClientInfo c) {
        OneTimeToken t = validToken(r.token(), OneTimeTokenPurpose.PASSWORD_RESET);
        User u = users.findById(t.getUserId()).orElseThrow(() -> ApiException.badRequest("Lien invalide ou expiré."));
        PasswordPolicy.check(r.newPassword(), u.getEmail()).ifPresent(m -> { throw ApiException.badRequest(m); });
        u.setPasswordHash(encoder.encode(r.newPassword()));
        u.setFailedLoginCount(0);
        u.setLockedUntil(null);
        users.save(u);
        t.setUsedAt(LocalDateTime.now());
        oneTime.save(t);
        sessions.revokeAll(u.getId(), null, "PASSWORD_RESET");
        events.info(u.getId(), "PASSWORD_RESET_DONE", "Toutes les sessions ont été fermées", c);
        notifications.notify(u.getId(), NotificationType.SECURITY_CHANGE, "Mot de passe réinitialisé", "Votre mot de passe a été réinitialisé.", "/account/security");
    }

    public String cookieMaxAgeSeconds() { return String.valueOf(props.jwt().refreshTtlDays() * 86400L); }

    public static HttpStatus smsUnavailable() { return HttpStatus.SERVICE_UNAVAILABLE; }
}
