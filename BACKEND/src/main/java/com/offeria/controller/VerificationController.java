package com.offeria.controller;

import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

/** Demandes de badge (professionnel / document) : l'utilisateur demande, seul un administrateur décide. */
@RestController
@Tag(name = "Vérifications")
public class VerificationController {
    public record RequestBody2(@NotNull UserVerificationType type, Long documentFileId, @Size(max = 500) String note) {}
    public record DecisionBody(@NotNull UserVerificationStatus decision, @Size(max = 500) String adminNote) {}
    public record VerificationDto(Long id, Long userId, String type, String status, Long documentFileId, String note, String adminNote, LocalDateTime createdAt, LocalDateTime reviewedAt) {}

    private final UserVerificationRepository repo;
    private final UserRepository users;
    private final ProfessionalProfileRepository pros;
    private final FileAssetRepository files;
    private final NotificationService notifications;
    private final AdminAudit audit;

    public VerificationController(UserVerificationRepository repo, UserRepository users, ProfessionalProfileRepository pros, FileAssetRepository files,
                                  NotificationService notifications, AdminAudit audit) {
        this.repo = repo;
        this.users = users;
        this.pros = pros;
        this.files = files;
        this.notifications = notifications;
        this.audit = audit;
    }

    @GetMapping({"/api/verifications", "/api/verifications/mine"})
    public List<VerificationDto> mine(@AuthenticationPrincipal AuthUser u) { return repo.findByUserIdOrderByCreatedAtDesc(u.id()).stream().map(VerificationController::dto).toList(); }

    @PostMapping("/api/verifications")
    @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public VerificationDto request(@Valid @org.springframework.web.bind.annotation.RequestBody RequestBody2 r, @AuthenticationPrincipal AuthUser u) {
        if (r.type() == UserVerificationType.EMAIL || r.type() == UserVerificationType.PHONE)
            throw ApiException.badRequest("La vérification e-mail / téléphone se fait par code, pas par demande manuelle.");
        if (repo.existsByUserIdAndTypeAndStatus(u.id(), r.type(), UserVerificationStatus.PENDING)) throw ApiException.conflict("Une demande est déjà en cours d'examen.");
        if (r.type() == UserVerificationType.PROFESSIONAL && pros.findByUserId(u.id()).isEmpty()) throw ApiException.badRequest("Créez d'abord votre profil professionnel.");
        if (r.documentFileId() != null) {
            FileAsset f = files.findById(r.documentFileId()).orElseThrow(() -> ApiException.notFound("Document"));
            if (!f.getOwnerId().equals(u.id())) throw ApiException.notFound("Document");
        }
        UserVerification v = new UserVerification();
        v.setUserId(u.id());
        v.setType(r.type());
        v.setStatus(UserVerificationStatus.PENDING);
        v.setDocumentFileId(r.documentFileId());
        v.setNote(r.note());
        v = repo.save(v);
        notifications.notifyAdmins("Nouvelle demande de vérification", r.type().name() + " — utilisateur #" + u.id(), "/admin/verifications");
        return dto(v);
    }

    @GetMapping("/api/admin/verifications")
    public List<VerificationDto> pending(@RequestParam(defaultValue = "PENDING") UserVerificationStatus status) {
        return repo.findByStatusOrderByCreatedAtAsc(status).stream().map(VerificationController::dto).toList();
    }

    @PutMapping("/api/admin/verifications/{id}")
    @Transactional
    public VerificationDto decide(@PathVariable Long id, @Valid @org.springframework.web.bind.annotation.RequestBody DecisionBody d, @AuthenticationPrincipal AuthUser admin) {
        if (d.decision() == UserVerificationStatus.PENDING) throw ApiException.badRequest("Décision invalide.");
        UserVerification v = repo.findById(id).orElseThrow(() -> ApiException.notFound("Demande"));
        v.setStatus(d.decision());
        v.setAdminNote(d.adminNote());
        v.setReviewedBy(admin.id());
        v.setReviewedAt(LocalDateTime.now());
        repo.save(v);
        if (v.getType() == UserVerificationType.PROFESSIONAL) {
            boolean ok = d.decision() == UserVerificationStatus.APPROVED;
            users.findById(v.getUserId()).ifPresent(x -> { x.setProfessionalVerified(ok); users.save(x); });
            pros.findByUserId(v.getUserId()).ifPresent(p -> { p.setVerified(ok); pros.save(p); });
        }
        audit.log(admin.id(), "VERIFICATION_" + d.decision(), "UserVerification", id, d.adminNote());
        notifications.notify(v.getUserId(), NotificationType.VERIFICATION_DECISION, "Votre demande de vérification : " + d.decision(), d.adminNote(), "/account/verification");
        return dto(v);
    }

    @PostMapping("/api/admin/users/{userId}/revoke-professional")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revoke(@PathVariable Long userId, @AuthenticationPrincipal AuthUser admin) {
        users.findById(userId).ifPresent(x -> { x.setProfessionalVerified(false); users.save(x); });
        pros.findByUserId(userId).ifPresent(p -> { p.setVerified(false); pros.save(p); });
        audit.log(admin.id(), "VERIFICATION_REVOKED", "User", userId, null);
    }

    static VerificationDto dto(UserVerification v) {
        return new VerificationDto(v.getId(), v.getUserId(), v.getType().name(), v.getStatus().name(), v.getDocumentFileId(), v.getNote(), v.getAdminNote(), v.getCreatedAt(), v.getReviewedAt());
    }
}
