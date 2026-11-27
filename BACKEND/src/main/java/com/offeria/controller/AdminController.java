package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

/** Administration : toutes les routes /api/admin/** exigent le rôle ADMIN (SecurityConfig) ; chaque action sensible est journalisée. */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administration")
public class AdminController {
    public record AdminUserDto(Long id, String email, String firstName, String lastName, String phone, String status, boolean emailVerified,
                               boolean professionalVerified, List<String> roles, LocalDateTime lastLoginAt, LocalDateTime createdAt) {}
    public record StatusBody(@NotNull UserStatus status, @Size(max = 300) String reason) {}
    public record ReportDecision(@NotNull ReportStatus status, @Size(max = 300) String resolution, boolean suspendContent) {}
    public record ReviewStatusBody(@NotNull ReviewStatus status) {}
    public record SuspiciousDecision(@NotNull SuspiciousActivityStatus status) {}
    public record SettingBody(@NotBlank @Size(max = 500) String value) {}

    private final UserRepository users;
    private final SessionService sessions;
    private final ReportRepository reports;
    private final ModerationService moderation;
    private final SuspiciousActivityRepository suspicious;
    private final SecurityEventRepository events;
    private final AdminActionRepository actions;
    private final PlatformSettingRepository settingsRepo;
    private final SettingService settings;
    private final RewardRedemptionRepository redemptions;
    private final LoyaltyService loyalty;
    private final ReviewService reviews;
    private final ReviewRepository reviewRepo;
    private final PaymentRepository payments;
    private final EmailOutboxRepository outbox;
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final ProfessionalProfileRepository pros;
    private final UserVerificationRepository verifications;
    private final ReservationRepository reservations;
    private final AdminAudit audit;
    private final NotificationService notifications;
    private final OfferRepository offerRepo;

    public AdminController(UserRepository users, SessionService sessions, ReportRepository reports, ModerationService moderation, SuspiciousActivityRepository suspicious,
                           SecurityEventRepository events, AdminActionRepository actions, PlatformSettingRepository settingsRepo, SettingService settings,
                           RewardRedemptionRepository redemptions, LoyaltyService loyalty, ReviewService reviews, ReviewRepository reviewRepo, PaymentRepository payments,
                           EmailOutboxRepository outbox, ProductRepository products, ServiceListingRepository services, ProfessionalProfileRepository pros,
                           UserVerificationRepository verifications, ReservationRepository reservations, AdminAudit audit, NotificationService notifications, OfferRepository offerRepo) {
        this.users = users;
        this.sessions = sessions;
        this.reports = reports;
        this.moderation = moderation;
        this.suspicious = suspicious;
        this.events = events;
        this.actions = actions;
        this.settingsRepo = settingsRepo;
        this.settings = settings;
        this.redemptions = redemptions;
        this.loyalty = loyalty;
        this.reviews = reviews;
        this.reviewRepo = reviewRepo;
        this.payments = payments;
        this.outbox = outbox;
        this.products = products;
        this.services = services;
        this.pros = pros;
        this.verifications = verifications;
        this.reservations = reservations;
        this.audit = audit;
        this.notifications = notifications;
        this.offerRepo = offerRepo;
    }

    /** Map tolérante aux valeurs nulles (Map.of les refuse). */
    private static Map<String, Object> m(Object... kv) {
        Map<String, Object> r = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) r.put((String) kv[i], kv[i + 1]);
        return r;
    }
    private static Pageable pg(int page, int size, Sort s) { return PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), s); }
    private static final Sort NEWEST = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("usersTotal", users.count());
        m.put("usersActive", users.countByStatus(UserStatus.ACTIVE));
        m.put("usersSuspended", users.countByStatus(UserStatus.SUSPENDED));
        m.put("products", products.count());
        m.put("services", services.count());
        m.put("professionals", pros.count());
        m.put("reservations", reservations.count());
        m.put("reportsOpen", reports.countByStatus(ReportStatus.OPEN));
        m.put("verificationsPending", verifications.countByStatus(UserVerificationStatus.PENDING));
        m.put("suspiciousOpen", suspicious.countByStatus(SuspiciousActivityStatus.OPEN));
        return m;
    }

    // ---- utilisateurs
    @GetMapping("/users")
    public PageResponse<AdminUserDto> users(@RequestParam(required = false) String q, @RequestParam(required = false) UserStatus status,
                                            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Specification<User> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (status != null) ps.add(cb.equal(root.get("status"), status));
            if (q != null && !q.isBlank()) {
                String pat = "%" + q.trim().toLowerCase(Locale.ROOT).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                ps.add(cb.or(cb.like(cb.lower(root.get("email")), pat, '\\'), cb.like(cb.lower(root.get("firstName")), pat, '\\'), cb.like(cb.lower(root.get("lastName")), pat, '\\')));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return PageResponse.of(users.findAll(spec, pg(page, size, NEWEST)), this::dto);
    }

    @PutMapping("/users/{id}/status")
    @Transactional
    public AdminUserDto setStatus(@PathVariable Long id, @Valid @RequestBody StatusBody b, @AuthenticationPrincipal AuthUser admin) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("Utilisateur"));
        if (u.getId().equals(admin.id())) throw ApiException.badRequest("Vous ne pouvez pas modifier votre propre statut.");
        if (b.status() == UserStatus.PENDING) throw ApiException.badRequest("Statut non autorisé.");
        if (u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getName())) && b.status() != UserStatus.ACTIVE)
            throw ApiException.forbidden("Un compte administrateur ne peut pas être suspendu ici.");
        u.setStatus(b.status());
        users.save(u);
        if (b.status() != UserStatus.ACTIVE) sessions.revokeAll(id, null, "ADMIN_" + b.status());
        audit.log(admin.id(), "USER_STATUS_" + b.status(), "User", id, b.reason());
        return dto(u);
    }

    // ---- signalements / modération
    @GetMapping("/reports")
    public PageResponse<SocialController.ReportDto> reports(@RequestParam(required = false) ReportStatus status, @RequestParam(required = false) ReportTargetType targetType,
                                                            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Specification<Report> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (status != null) ps.add(cb.equal(root.get("status"), status));
            if (targetType != null) ps.add(cb.equal(root.get("targetType"), targetType));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return PageResponse.of(reports.findAll(spec, pg(page, size, NEWEST)), SocialController::dto);
    }

    @PutMapping("/reports/{id}")
    @Transactional
    public SocialController.ReportDto decideReport(@PathVariable Long id, @Valid @RequestBody ReportDecision d, @AuthenticationPrincipal AuthUser admin) {
        Report r = reports.findById(id).orElseThrow(() -> ApiException.notFound("Signalement"));
        if (d.status() == ReportStatus.OPEN) throw ApiException.badRequest("Décision invalide.");
        r.setStatus(d.status());
        r.setResolution(d.resolution());
        reports.save(r);
        if (d.suspendContent() && d.status() == ReportStatus.RESOLVED) moderation.suspendContent(r.getTargetType(), r.getTargetId());
        audit.log(admin.id(), "REPORT_" + d.status() + (d.suspendContent() ? "_SUSPEND" : ""), r.getTargetType().name(), r.getTargetId(), d.resolution());
        notifications.notify(r.getReporterId(), NotificationType.MODERATION, "Votre signalement a été traité", d.resolution(), null);
        return SocialController.dto(r);
    }

    @GetMapping("/reviews")
    public PageResponse<Map<String, Object>> reviews(@RequestParam(required = false) ReviewStatus status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Pageable p = pg(page, size, NEWEST);
        Page<Review> r = status == null ? reviewRepo.findAll(p) : reviewRepo.findAll((root, cq, cb) -> cb.equal(root.get("status"), status), p);
        return PageResponse.of(r, x -> m("id", x.getId(), "reviewerId", x.getReviewerId(), "rating", x.getRating(), "commentText", x.getCommentText(),
                "status", x.getStatus().name(), "createdAt", x.getCreatedAt()));
    }

    @PutMapping("/reviews/{id}/status")
    public void reviewStatus(@PathVariable Long id, @Valid @RequestBody ReviewStatusBody b, @AuthenticationPrincipal AuthUser admin) {
        reviews.setStatus(id, b.status());
        audit.log(admin.id(), "REVIEW_" + b.status(), "Review", id, null);
    }

    // ---- sécurité (listes simples, récentes d'abord)
    @GetMapping("/suspicious")
    public List<Map<String, Object>> suspicious(@RequestParam(required = false) SuspiciousActivityStatus status) {
        Pageable p = pg(0, 100, NEWEST);
        return (status == null ? suspicious.findAll(p) : suspicious.findByStatus(status, p)).stream()
                .map(s -> m("id", s.getId(), "userId", s.getUserId(), "ruleCode", s.getRuleCode(), "detail", s.getDetail(), "score", s.getScore(),
                        "status", s.getStatus().name(), "createdAt", s.getCreatedAt())).toList();
    }

    @PutMapping("/suspicious/{id}")
    @Transactional
    public void decideSuspicious(@PathVariable Long id, @Valid @RequestBody SuspiciousDecision d, @AuthenticationPrincipal AuthUser admin) {
        SuspiciousActivity s = suspicious.findById(id).orElseThrow(() -> ApiException.notFound("Alerte"));
        if (d.status() == SuspiciousActivityStatus.OPEN) throw ApiException.badRequest("Décision invalide.");
        s.setStatus(d.status());
        s.setReviewedBy(admin.id());
        s.setReviewedAt(LocalDateTime.now());
        suspicious.save(s);
        audit.log(admin.id(), "SUSPICIOUS_" + d.status(), "SuspiciousActivity", id, null);
    }

    @GetMapping("/security-events")
    public List<Map<String, Object>> securityEvents(@RequestParam(required = false) SecurityEventSeverity severity, @RequestParam(required = false) String type,
                                                    @RequestParam(required = false) Long userId) {
        Specification<SecurityEvent> spec = (root, cq, cb) -> {
            List<Predicate> ps = new ArrayList<>();
            if (severity != null) ps.add(cb.equal(root.get("severity"), severity));
            if (type != null && !type.isBlank()) ps.add(cb.equal(root.get("type"), type.trim()));
            if (userId != null) ps.add(cb.equal(root.get("userId"), userId));
            return cb.and(ps.toArray(new Predicate[0]));
        };
        return events.findAll(spec, pg(0, 200, NEWEST)).stream().map(e -> m("id", e.getId(), "userId", e.getUserId(), "type", e.getType(), "ip", e.getIpAddress(),
                "detail", e.getDetail(), "severity", e.getSeverity().name(), "createdAt", e.getCreatedAt())).toList();
    }

    @GetMapping("/actions")
    public List<Map<String, Object>> actions() {
        return actions.findAll(pg(0, 200, NEWEST)).stream().map(a -> m("id", a.getId(), "adminId", a.getAdminId(), "action", a.getAction(), "targetType", a.getTargetType(),
                "targetId", a.getTargetId(), "detail", a.getDetail(), "createdAt", a.getCreatedAt())).toList();
    }

    // ---- paramètres
    @GetMapping("/settings")
    public List<Map<String, Object>> settings() {
        return settingsRepo.findAll(Sort.by("settingKey")).stream().map(s -> m("key", s.getSettingKey(), "value", s.getSettingValue(), "description", s.getDescription())).toList();
    }

    @PutMapping("/settings/{key}")
    public void putSetting(@PathVariable String key, @Valid @RequestBody SettingBody b, @AuthenticationPrincipal AuthUser admin) {
        if (settingsRepo.findBySettingKey(key).isEmpty()) throw ApiException.notFound("Paramètre");
        settings.set(key, b.value(), null);
        audit.log(admin.id(), "SETTING_UPDATED", "PlatformSetting", null, key);
    }

    // ---- fidélité, paiements, e-mails de développement
    @GetMapping("/redemptions")
    public List<Map<String, Object>> redemptions(@RequestParam(required = false) RewardRedemptionStatus status) {
        Pageable p = pg(0, 200, NEWEST);
        return (status == null ? redemptions.findAll(p) : redemptions.findByStatus(status, p)).stream()
                .map(r -> m("id", r.getId(), "userId", r.getUserId(), "rewardId", r.getRewardId(), "points", r.getPointsSpent(), "status", r.getStatus().name(),
                        "code", r.getCode(), "createdAt", r.getCreatedAt())).toList();
    }

    @PostMapping("/redemptions/{id}/fulfill")
    public void fulfill(@PathVariable Long id, @AuthenticationPrincipal AuthUser admin) { loyalty.fulfill(id); audit.log(admin.id(), "REDEMPTION_FULFILLED", "RewardRedemption", id, null); }

    @PostMapping("/redemptions/{id}/cancel")
    public void cancel(@PathVariable Long id, @AuthenticationPrincipal AuthUser admin) { loyalty.cancelRedemption(id); audit.log(admin.id(), "REDEMPTION_CANCELLED", "RewardRedemption", id, null); }

    @GetMapping("/payments")
    public List<Map<String, Object>> payments() {
        return payments.findAll(pg(0, 200, NEWEST)).stream().map(x -> m("id", x.getId(), "userId", x.getUserId(), "amount", x.getAmount(), "currency", x.getCurrency(),
                "provider", x.getProvider(), "status", x.getStatus().name(), "refCode", x.getRefCode(), "demo", Boolean.TRUE.equals(x.getDemo()), "createdAt", x.getCreatedAt())).toList();
    }

    @GetMapping("/outbox")
    public List<Map<String, Object>> outbox() {
        return outbox.findAll(pg(0, 100, NEWEST)).stream().map(o -> m("id", o.getId(), "to", o.getToAddress(), "subject", o.getSubject(), "body", o.getBody(),
                "status", o.getStatus().name(), "createdAt", o.getCreatedAt())).toList();
    }

    // ---- supervision des opérations
    @GetMapping("/offers")
    public PageResponse<Map<String, Object>> offers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return PageResponse.of(offerRepo.findAll(pg(page, size, NEWEST)), o -> m("id", o.getId(), "requestId", o.getRequestId(), "senderId", o.getSenderId(), "price", o.getPrice(),
                "status", o.getStatus().name(), "createdAt", o.getCreatedAt()));
    }

    @GetMapping("/reservations")
    public PageResponse<Map<String, Object>> reservations(@RequestParam(required = false) ReservationStatus status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Pageable p = pg(page, size, Sort.by(Sort.Direction.DESC, "startAt", "id"));
        Page<Reservation> r = status == null ? reservations.findAll(p) : reservations.findAll((root, cq, cb) -> cb.equal(root.get("status"), status), p);
        return PageResponse.of(r, x -> m("id", x.getId(), "clientId", x.getClientId(), "profileId", x.getProfileId(), "startAt", x.getStartAt(), "status", x.getStatus().name()));
    }

    private AdminUserDto dto(User u) {
        return new AdminUserDto(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getPhone(), u.getStatus().name(), u.isEmailVerified(), u.isProfessionalVerified(),
                u.getRoles().stream().map(Role::getName).sorted().toList(), u.getLastLoginAt(), u.getCreatedAt());
    }
}
