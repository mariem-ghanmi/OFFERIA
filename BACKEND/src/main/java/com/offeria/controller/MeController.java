package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.dto.auth.AuthDtos.*;
import com.offeria.entity.*;
import com.offeria.enums.UserProfileProfileVisibility;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import com.offeria.util.PhoneUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/me")
@Tag(name = "Mon compte")
public class MeController {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final UserSessionRepository sessionRepo;
    private final SecurityEventRepository eventRepo;
    private final FileAssetRepository files;
    private final UserService userService;
    private final AuthService auth;
    private final SessionService sessions;
    private final TwoFactorService twoFactor;
    private final SecurityEventService events;
    private final SmsGateway sms;
    private final OneTimeTokenRepository oneTime;

    public MeController(UserRepository users, UserProfileRepository profiles, UserSessionRepository sessionRepo,
                        SecurityEventRepository eventRepo, FileAssetRepository files, UserService userService, AuthService auth,
                        SessionService sessions, TwoFactorService twoFactor, SecurityEventService events, SmsGateway sms,
                        OneTimeTokenRepository oneTime) {
        this.users = users;
        this.profiles = profiles;
        this.sessionRepo = sessionRepo;
        this.eventRepo = eventRepo;
        this.files = files;
        this.userService = userService;
        this.auth = auth;
        this.sessions = sessions;
        this.twoFactor = twoFactor;
        this.events = events;
        this.sms = sms;
        this.oneTime = oneTime;
    }

    private User me(AuthUser u) { return users.findById(u.id()).orElseThrow(() -> ApiException.unauthorized("Compte introuvable.")); }

    @GetMapping
    public UserDto get(@AuthenticationPrincipal AuthUser u) { return userService.toDto(me(u)); }

    @GetMapping("/profile")
    public MeProfileDto profile(@AuthenticationPrincipal AuthUser u) { return userService.profileOf(u.id()); }

    @PutMapping
    @Transactional
    public UserDto update(@Valid @RequestBody UpdateMeRequest r, @AuthenticationPrincipal AuthUser au, HttpServletRequest req) {
        User u = me(au);
        u.setFirstName(r.firstName().trim());
        u.setLastName(r.lastName().trim());
        String newPhone = null;
        if (r.phone() != null && !r.phone().isBlank()) {
            newPhone = PhoneUtil.normalizeTn(r.phone());
            if (newPhone == null) throw ApiException.badRequest("Numéro de téléphone tunisien invalide (8 chiffres).");
        }
        if (!java.util.Objects.equals(newPhone, u.getPhone())) {
            u.setPhone(newPhone);
            u.setPhoneVerified(false);
            events.info(u.getId(), "PHONE_CHANGED", null, ClientInfo.of(req));
        }
        users.save(u);
        UserProfile p = profiles.findByUserId(u.getId()).orElseGet(() -> { UserProfile n = new UserProfile(); n.setUserId(u.getId()); return n; });
        p.setBio(r.bio());
        p.setAddress(r.address());
        p.setGovernorateId(r.governorateId());
        p.setCityId(r.cityId());
        p.setBirthDate(r.birthDate());
        if (r.showPhone() != null) p.setShowPhone(r.showPhone());
        if (r.showEmail() != null) p.setShowEmail(r.showEmail());
        if (r.profileVisibility() != null) p.setProfileVisibility(UserProfileProfileVisibility.valueOf(r.profileVisibility()));
        if (r.locale() != null) p.setLocale(r.locale());
        if (r.avatarFileId() != null) {
            FileAsset f = files.findById(r.avatarFileId()).orElseThrow(() -> ApiException.badRequest("Fichier introuvable."));
            if (!u.getId().equals(f.getOwnerId()) || !f.getContentType().startsWith("image/")) throw ApiException.forbidden("Fichier non autorisé.");
            p.setAvatarFileId(f.getId());
        } else {
            p.setAvatarFileId(null);
        }
        profiles.save(p);
        return userService.toDto(u);
    }

    @PutMapping("/password")
    public MessageResponse password(@Valid @RequestBody ChangePasswordRequest r, @AuthenticationPrincipal AuthUser u, HttpServletRequest req) {
        auth.changePassword(u.id(), u.sessionId(), r, ClientInfo.of(req));
        return new MessageResponse("Mot de passe modifié. Vos autres sessions ont été fermées.");
    }

    // ---- sessions et appareils
    @GetMapping("/sessions")
    public List<SessionDto> sessions(@AuthenticationPrincipal AuthUser u) {
        return sessionRepo.findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastActiveAtDesc(u.id(), LocalDateTime.now()).stream()
                .map(s -> new SessionDto(s.getId(), s.getUserAgent(), s.getIpAddress(), s.getCreatedAt(), s.getLastActiveAt(),
                        s.getExpiresAt(), s.getId().equals(u.sessionId()))).toList();
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable Long id, @AuthenticationPrincipal AuthUser u, HttpServletRequest req) {
        UserSession s = sessionRepo.findById(id).filter(x -> x.getUserId().equals(u.id())).orElseThrow(() -> ApiException.notFound("Session"));
        sessions.revoke(s, "REVOKED_BY_USER");
        events.info(u.id(), "SESSION_REVOKED", "Session #" + id, ClientInfo.of(req));
    }

    @PostMapping("/sessions/revoke-others")
    public MessageResponse revokeOthers(@AuthenticationPrincipal AuthUser u, HttpServletRequest req) {
        sessions.revokeAll(u.id(), u.sessionId(), "REVOKED_OTHERS");
        events.info(u.id(), "SESSIONS_REVOKED_OTHERS", null, ClientInfo.of(req));
        return new MessageResponse("Les autres sessions ont été fermées.");
    }

    @GetMapping("/security-events")
    public PageResponse<SecurityEventDto> securityEvents(@RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "20") int size, @AuthenticationPrincipal AuthUser u) {
        var p = eventRepo.findByUserId(u.id(), PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.of(p, e -> new SecurityEventDto(e.getId(), e.getType(), e.getSeverity().name(), e.getDetail(), e.getIpAddress(), e.getUserAgent(), e.getCreatedAt()));
    }

    // ---- double authentification
    @GetMapping("/2fa")
    public Map<String, Object> twoFactorStatus(@AuthenticationPrincipal AuthUser u) {
        boolean on = twoFactor.isEnabled(u.id());
        return Map.of("enabled", on, "remainingRecoveryCodes", on ? twoFactor.remainingRecoveryCodes(u.id()) : 0);
    }

    @PostMapping("/2fa/setup")
    public TwoFactorSetupResponse setup(@AuthenticationPrincipal AuthUser u) { return twoFactor.setup(me(u)); }

    @PostMapping("/2fa/enable")
    public RecoveryCodesResponse enable(@Valid @RequestBody CodeRequest r, @AuthenticationPrincipal AuthUser u) { return twoFactor.enable(u.id(), r.code().trim()); }

    @PostMapping("/2fa/disable")
    public MessageResponse disable(@Valid @RequestBody PasswordAndCodeRequest r, @AuthenticationPrincipal AuthUser u) {
        twoFactor.disable(u.id(), r.password(), r.code().trim());
        return new MessageResponse("Double authentification désactivée.");
    }

    @PostMapping("/2fa/recovery-codes")
    public RecoveryCodesResponse regenerate(@Valid @RequestBody PasswordAndCodeRequest r, @AuthenticationPrincipal AuthUser u) {
        return twoFactor.regenerate(u.id(), r.password(), r.code().trim());
    }

    // ---- téléphone (OTP) : indisponible tant qu'aucun fournisseur SMS n'est configuré
    @PostMapping("/phone/send-otp")
    public MessageResponse sendOtp(@AuthenticationPrincipal AuthUser au) {
        User u = me(au);
        if (u.getPhone() == null) throw ApiException.badRequest("Renseignez d'abord votre numéro de téléphone.");
        if (!sms.configured()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "SMS_NOT_CONFIGURED",
                "Le service SMS n'est pas configuré : la vérification du téléphone par OTP est indisponible.");
        String code = com.offeria.util.TokenUtil.randomDigits(6);
        OneTimeToken t = new OneTimeToken();
        t.setUserId(u.getId());
        t.setPurpose(com.offeria.enums.OneTimeTokenPurpose.PHONE_OTP);
        t.setTokenHash(com.offeria.util.TokenUtil.sha256Hex(u.getId() + ":" + code));
        t.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        oneTime.save(t);
        sms.send(u.getPhone(), "OFFERIA : votre code est " + code);
        return new MessageResponse("Code envoyé.");
    }

    @PostMapping("/phone/verify-otp")
    @Transactional
    public MessageResponse verifyOtp(@Valid @RequestBody CodeRequest r, @AuthenticationPrincipal AuthUser au) {
        if (!sms.configured()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "SMS_NOT_CONFIGURED", "Le service SMS n'est pas configuré.");
        String hash = com.offeria.util.TokenUtil.sha256Hex(au.id() + ":" + r.code().trim());
        OneTimeToken t = oneTime.findFirstByUserIdAndPurposeAndUsedAtIsNullOrderByCreatedAtDesc(au.id(), com.offeria.enums.OneTimeTokenPurpose.PHONE_OTP)
                .orElseThrow(() -> ApiException.badRequest("Code invalide ou expiré."));
        t.setAttempts(t.getAttempts() + 1);
        if (t.getAttempts() > 5 || t.getExpiresAt().isBefore(LocalDateTime.now()) || !t.getTokenHash().equals(hash)) {
            oneTime.save(t);
            throw ApiException.badRequest("Code invalide ou expiré.");
        }
        t.setUsedAt(LocalDateTime.now());
        oneTime.save(t);
        User u = me(au);
        u.setPhoneVerified(true);
        users.save(u);
        return new MessageResponse("Téléphone vérifié.");
    }
}
