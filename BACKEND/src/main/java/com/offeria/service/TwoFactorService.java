package com.offeria.service;

import com.offeria.dto.auth.AuthDtos.*;
import com.offeria.entity.RecoveryCode;
import com.offeria.entity.TwoFactorConfiguration;
import com.offeria.entity.User;
import com.offeria.exception.ApiException;
import com.offeria.repository.RecoveryCodeRepository;
import com.offeria.repository.TwoFactorConfigurationRepository;
import com.offeria.repository.UserRepository;
import com.offeria.util.QrUtil;
import com.offeria.util.TokenUtil;
import com.offeria.util.Totp;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** Double authentification TOTP facultative + codes de récupération à usage unique (stockés hachés BCrypt). */
@Service
public class TwoFactorService {
    private final TwoFactorConfigurationRepository configs;
    private final RecoveryCodeRepository recovery;
    private final UserRepository users;
    private final CryptoService crypto;
    private final PasswordEncoder encoder;
    private final SecurityEventService events;
    private final NotificationService notifications;

    public TwoFactorService(TwoFactorConfigurationRepository configs, RecoveryCodeRepository recovery, UserRepository users,
                            CryptoService crypto, PasswordEncoder encoder, SecurityEventService events, NotificationService notifications) {
        this.configs = configs;
        this.recovery = recovery;
        this.users = users;
        this.crypto = crypto;
        this.encoder = encoder;
        this.events = events;
        this.notifications = notifications;
    }

    public boolean isEnabled(Long userId) {
        return configs.findByUserId(userId).map(c -> Boolean.TRUE.equals(c.getEnabled())).orElse(false);
    }

    @Transactional
    public TwoFactorSetupResponse setup(User u) {
        if (isEnabled(u.getId())) throw ApiException.conflict("La double authentification est déjà activée.");
        String secret = Totp.generateSecret();
        TwoFactorConfiguration cfg = configs.findByUserId(u.getId()).orElseGet(TwoFactorConfiguration::new);
        cfg.setUserId(u.getId());
        cfg.setSecretEncrypted(crypto.encrypt(secret));
        cfg.setEnabled(false);
        configs.save(cfg);
        String uri = Totp.otpauthUri("OFFERIA", u.getEmail(), secret);
        return new TwoFactorSetupResponse(secret, uri, Base64.getEncoder().encodeToString(QrUtil.png(uri, 240)));
    }

    @Transactional
    public RecoveryCodesResponse enable(Long userId, String code) {
        TwoFactorConfiguration cfg = configs.findByUserId(userId).orElseThrow(() -> ApiException.badRequest("Lancez d'abord la configuration."));
        if (Boolean.TRUE.equals(cfg.getEnabled())) throw ApiException.conflict("Déjà activée.");
        if (!Totp.verify(crypto.decrypt(cfg.getSecretEncrypted()), code, Instant.now().getEpochSecond())) {
            throw ApiException.badRequest("Code invalide.");
        }
        cfg.setEnabled(true);
        cfg.setConfirmedAt(LocalDateTime.now());
        configs.save(cfg);
        events.info(userId, "TWO_FACTOR_ENABLED", null, null);
        notifications.notify(userId, NotificationType.SECURITY_CHANGE, "Double authentification activée", "La 2FA est maintenant active sur votre compte.", "/account/security");
        return new RecoveryCodesResponse(generateRecoveryCodes(userId), "Conservez ces codes en lieu sûr : ils ne seront plus affichés.");
    }

    @Transactional
    public List<String> generateRecoveryCodes(Long userId) {
        recovery.deleteByUserId(userId);
        List<String> out = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            String code = TokenUtil.recoveryCode();
            out.add(code);
            RecoveryCode rc = new RecoveryCode();
            rc.setUserId(userId);
            rc.setCodeHash(encoder.encode(code));
            recovery.save(rc);
        }
        return out;
    }

    @Transactional
    public RecoveryCodesResponse regenerate(Long userId, String password, String code) {
        confirmPasswordAndCode(userId, password, code);
        events.info(userId, "RECOVERY_CODES_REGENERATED", null, null);
        return new RecoveryCodesResponse(generateRecoveryCodes(userId), "Les anciens codes sont invalidés.");
    }

    @Transactional
    public void disable(Long userId, String password, String code) {
        confirmPasswordAndCode(userId, password, code);
        recovery.deleteByUserId(userId);
        configs.deleteByUserId(userId);
        events.warn(userId, "TWO_FACTOR_DISABLED", null, null);
        notifications.notify(userId, NotificationType.SECURITY_CHANGE, "Double authentification désactivée", "La 2FA a été désactivée sur votre compte.", "/account/security");
    }

    private void confirmPasswordAndCode(Long userId, String password, String code) {
        User u = users.findById(userId).orElseThrow(() -> ApiException.notFound("Compte"));
        if (!encoder.matches(password, u.getPasswordHash())) throw ApiException.badRequest("Mot de passe incorrect.");
        if (!isEnabled(userId) || !verifyTotp(userId, code)) throw ApiException.badRequest("Code invalide.");
    }

    public boolean verifyTotp(Long userId, String code) {
        return configs.findByUserId(userId)
                .filter(c -> Boolean.TRUE.equals(c.getEnabled()))
                .map(c -> Totp.verify(crypto.decrypt(c.getSecretEncrypted()), code, Instant.now().getEpochSecond()))
                .orElse(false);
    }

    /** Consomme un code de récupération (usage unique). */
    @Transactional
    public boolean consumeRecoveryCode(Long userId, String code) {
        String normalized = code.trim().toLowerCase();
        for (RecoveryCode rc : recovery.findByUserIdAndUsedAtIsNull(userId)) {
            if (encoder.matches(normalized, rc.getCodeHash())) {
                rc.setUsedAt(LocalDateTime.now());
                recovery.save(rc);
                return true;
            }
        }
        return false;
    }

    public int remainingRecoveryCodes(Long userId) { return recovery.findByUserIdAndUsedAtIsNull(userId).size(); }
}
