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
import java.util.*;

/** Favoris et signalements côté utilisateur. */
@RestController
@Tag(name = "Favoris et signalements")
public class SocialController {
    public record FavoriteRequest(@NotNull FavoriteTargetType targetType, @NotNull Long targetId) {}
    public record FavoriteDto(Long id, String targetType, Long targetId, String title, String subtitle, boolean available) {}
    public record ReportRequest(@NotNull ReportTargetType targetType, @NotNull Long targetId, @NotBlank @Size(max = 100) String reason, @Size(max = 3000) String description) {}
    public record ReportDto(Long id, String targetType, Long targetId, String reason, String status, String resolution, LocalDateTime createdAt) {}

    private final FavoriteRepository favorites;
    private final ProductRepository products;
    private final ServiceListingRepository services;
    private final ProfessionalProfileRepository pros;
    private final NotificationService notifications;
    private final ReportService reportService;
    private final ReportRepository reports;

    public SocialController(FavoriteRepository favorites, ProductRepository products, ServiceListingRepository services, ProfessionalProfileRepository pros,
                            NotificationService notifications, ReportService reportService, ReportRepository reports) {
        this.favorites = favorites;
        this.products = products;
        this.services = services;
        this.pros = pros;
        this.notifications = notifications;
        this.reportService = reportService;
        this.reports = reports;
    }

    @PostMapping("/api/favorites")
    @Transactional
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteDto add(@Valid @RequestBody FavoriteRequest r, @AuthenticationPrincipal AuthUser u) {
        Long owner = switch (r.targetType()) {
            case PRODUCT -> products.findById(r.targetId()).filter(p -> p.getStatus() == ProductStatus.PUBLISHED).map(Product::getOwnerId).orElse(null);
            case SERVICE -> services.findById(r.targetId()).filter(s -> s.getStatus() == ServiceListingStatus.PUBLISHED).map(ServiceListing::getOwnerId).orElse(null);
            case PROFILE -> pros.findById(r.targetId()).filter(p -> Boolean.TRUE.equals(p.getActive())).map(ProfessionalProfile::getUserId).orElse(null);
        };
        if (owner == null) throw ApiException.notFound("Élément");
        Favorite f = favorites.findByUserIdAndTargetTypeAndTargetId(u.id(), r.targetType(), r.targetId()).orElse(null);
        if (f == null) { // pas de doublon : l'ajout est idempotent
            f = new Favorite();
            f.setUserId(u.id());
            f.setTargetType(r.targetType());
            f.setTargetId(r.targetId());
            f = favorites.save(f);
            if (!owner.equals(u.id())) notifications.notify(owner, NotificationType.FAVORITE_ADDED, "Votre annonce a été ajoutée aux favoris", null, null);
        }
        return dto(f);
    }

    @DeleteMapping("/api/favorites")
    @Transactional
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@RequestParam FavoriteTargetType targetType, @RequestParam Long targetId, @AuthenticationPrincipal AuthUser u) {
        favorites.deleteByUserIdAndTargetTypeAndTargetId(u.id(), targetType, targetId);
    }

    @GetMapping("/api/favorites")
    public List<FavoriteDto> list(@RequestParam(required = false) FavoriteTargetType targetType, @AuthenticationPrincipal AuthUser u) {
        List<Favorite> all = targetType == null ? favorites.findByUserIdOrderByCreatedAtDesc(u.id()) : favorites.findByUserIdAndTargetTypeOrderByCreatedAtDesc(u.id(), targetType);
        return all.stream().map(this::dto).toList();
    }

    private FavoriteDto dto(Favorite f) {
        return switch (f.getTargetType()) {
            case PRODUCT -> products.findById(f.getTargetId()).map(p -> new FavoriteDto(f.getId(), "PRODUCT", p.getId(), p.getTitle(), p.getPrice() + " TND", p.getStatus() == ProductStatus.PUBLISHED))
                    .orElse(new FavoriteDto(f.getId(), "PRODUCT", f.getTargetId(), "Produit supprimé", null, false));
            case SERVICE -> services.findById(f.getTargetId()).map(s -> new FavoriteDto(f.getId(), "SERVICE", s.getId(), s.getTitle(), s.getPrice() == null ? "Sur devis" : s.getPrice() + " TND", s.getStatus() == ServiceListingStatus.PUBLISHED))
                    .orElse(new FavoriteDto(f.getId(), "SERVICE", f.getTargetId(), "Service supprimé", null, false));
            case PROFILE -> pros.findById(f.getTargetId()).map(p -> new FavoriteDto(f.getId(), "PROFILE", p.getId(), p.getDisplayName(), p.getHeadline(), Boolean.TRUE.equals(p.getActive())))
                    .orElse(new FavoriteDto(f.getId(), "PROFILE", f.getTargetId(), "Profil supprimé", null, false));
        };
    }

    @PostMapping("/api/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportDto report(@Valid @RequestBody ReportRequest r, @AuthenticationPrincipal AuthUser u) {
        return dto(reportService.create(u.id(), r.targetType(), r.targetId(), r.reason(), r.description()));
    }

    @GetMapping("/api/reports/mine")
    public List<ReportDto> myReports(@AuthenticationPrincipal AuthUser u) { return reports.findByReporterIdOrderByCreatedAtDesc(u.id()).stream().map(SocialController::dto).toList(); }

    static ReportDto dto(Report r) {
        return new ReportDto(r.getId(), r.getTargetType().name(), r.getTargetId(), r.getReason(), r.getStatus().name(), r.getResolution(), r.getCreatedAt());
    }
}
