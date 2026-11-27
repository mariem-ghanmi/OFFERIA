package com.offeria.controller;

import com.offeria.config.AppProperties;
import com.offeria.dto.auth.AuthDtos.PublicUser;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.exception.ApiException;
import com.offeria.repository.*;
import com.offeria.security.AuthUser;
import com.offeria.service.UserService;
import com.offeria.util.QrUtil;
import com.offeria.util.TokenUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

/** Profil professionnel public (agrégat) et QR OFFERIA PRO. La recherche est dans ProSearchController. */
@RestController
@Tag(name = "Profil pro public / QR")
public class PublicProController {
    private final ProfessionalProfileRepository profiles;
    private final ProfessionalSkillRepository skills;
    private final ProfessionalProjectRepository projects;
    private final BeforeAfterPairRepository pairs;
    private final ProfessionalAvailabilityRepository availability;
    private final ServiceListingRepository services;
    private final ProductRepository products;
    private final ProfessionalQrCodeRepository qrs;
    private final UserService userService;
    private final AppProperties props;

    public PublicProController(ProfessionalProfileRepository profiles, ProfessionalSkillRepository skills, ProfessionalProjectRepository projects,
                               BeforeAfterPairRepository pairs, ProfessionalAvailabilityRepository availability, ServiceListingRepository services,
                               ProductRepository products, ProfessionalQrCodeRepository qrs, UserService userService, AppProperties props) {
        this.profiles = profiles;
        this.skills = skills;
        this.projects = projects;
        this.pairs = pairs;
        this.availability = availability;
        this.services = services;
        this.products = products;
        this.qrs = qrs;
        this.userService = userService;
        this.props = props;
    }

    private static Map<String, Object> m(Object... kv) {
        Map<String, Object> r = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) r.put((String) kv[i], kv[i + 1]);
        return r;
    }

    @GetMapping("/api/public/pro/{slug}")
    @Transactional
    public Map<String, Object> bySlug(@PathVariable String slug) {
        ProfessionalProfile p = profiles.findBySlug(slug).filter(x -> Boolean.TRUE.equals(x.getActive())).orElseThrow(() -> new ApiException(HttpStatus.GONE, "PROFILE_INACTIVE", "Ce profil n'est plus accessible."));
        profiles.incrementViews(p.getId());
        return bundle(p);
    }

    /** Cible du QR : renvoie le slug du profil public ; 404 si inconnu, 410 si le QR ou le profil est désactivé. */
    @GetMapping("/api/public/qr/{token}")
    public Map<String, Object> byQr(@PathVariable String token) {
        ProfessionalQrCode q = qrs.findByToken(token).orElseThrow(() -> ApiException.notFound("QR"));
        ProfessionalProfile p = profiles.findById(q.getProfileId()).orElseThrow(() -> ApiException.notFound("Profil"));
        if (!Boolean.TRUE.equals(q.getActive()) || !Boolean.TRUE.equals(p.getActive())) throw new ApiException(HttpStatus.GONE, "QR_INACTIVE", "Ce QR code n'est plus actif.");
        return m("slug", p.getSlug());
    }

    @GetMapping("/api/pro/me")
    public ProfessionalProfile me(@AuthenticationPrincipal AuthUser u) {
        return profiles.findByUserId(u.id()).orElseThrow(() -> ApiException.notFound("Profil professionnel"));
    }

    @GetMapping("/api/pro/me/qr")
    @Transactional
    public Map<String, Object> myQr(@AuthenticationPrincipal AuthUser u) { return info(qr(mine(u))); }

    @GetMapping(value = "/api/pro/me/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    @Transactional
    public byte[] myQrImage(@RequestParam(defaultValue = "512") int size, @AuthenticationPrincipal AuthUser u) {
        ProfessionalQrCode q = qr(mine(u));
        if (size >= 800) { q.setDownloadCount(q.getDownloadCount() + 1); qrs.save(q); } // téléchargement en haute résolution
        return QrUtil.png(props.frontendUrl() + "/qr/" + q.getToken(), Math.max(128, Math.min(1024, size)));
    }

    /** Régénérer invalide l'ancien QR imprimé (nouveau jeton). */
    @PostMapping("/api/pro/me/qr/regenerate")
    @Transactional
    public Map<String, Object> regenerate(@AuthenticationPrincipal AuthUser u) {
        ProfessionalQrCode q = qr(mine(u));
        q.setToken(TokenUtil.randomToken(24));
        q.setActive(true);
        return info(qrs.save(q));
    }

    @PostMapping("/api/pro/me/qr/active")
    @Transactional
    public Map<String, Object> setActive(@RequestParam boolean value, @AuthenticationPrincipal AuthUser u) {
        ProfessionalQrCode q = qr(mine(u));
        q.setActive(value);
        return info(qrs.save(q));
    }

    private ProfessionalProfile mine(AuthUser u) { return profiles.findByUserId(u.id()).orElseThrow(() -> ApiException.notFound("Profil professionnel")); }

    private ProfessionalQrCode qr(ProfessionalProfile p) {
        return qrs.findByProfileId(p.getId()).orElseGet(() -> {
            ProfessionalQrCode q = new ProfessionalQrCode();
            q.setProfileId(p.getId());
            q.setToken(TokenUtil.randomToken(24));
            q.setActive(true);
            return qrs.save(q);
        });
    }

    private Map<String, Object> info(ProfessionalQrCode q) {
        return m("token", q.getToken(), "url", props.frontendUrl() + "/qr/" + q.getToken(), "active", Boolean.TRUE.equals(q.getActive()), "downloadCount", q.getDownloadCount());
    }

    private Map<String, Object> bundle(ProfessionalProfile p) {
        boolean show = Boolean.TRUE.equals(p.getShowContact());
        Map<String, Object> prof = m("id", p.getId(), "userId", p.getUserId(), "slug", p.getSlug(), "displayName", p.getDisplayName(), "headline", p.getHeadline(),
                "description", p.getDescription(), "categoryId", p.getCategoryId(), "experienceYears", p.getExperienceYears(), "governorateId", p.getGovernorateId(),
                "cityId", p.getCityId(), "serviceZone", p.getServiceZone(), "verified", Boolean.TRUE.equals(p.getVerified()), "ratingAvg", p.getRatingAvg(),
                "ratingCount", p.getRatingCount(), "viewCount", p.getViewCount(), "contactPhone", show ? p.getContactPhone() : null, "contactEmail", show ? p.getContactEmail() : null);
        List<PublicUser> owner = userService.publicCards(List.of(p.getUserId()), false);
        return m("profile", prof,
                "owner", owner.isEmpty() ? null : owner.get(0),
                "verified", Boolean.TRUE.equals(p.getVerified()),
                "skills", skills.findByProfileId(p.getId()).stream().map(s -> m("id", s.getId(), "name", s.getName())).toList(),
                "services", services.findTop12ByOwnerIdAndStatusOrderByCreatedAtDesc(p.getUserId(), ServiceListingStatus.PUBLISHED).stream()
                        .map(s -> m("id", s.getId(), "title", s.getTitle(), "price", s.getPrice(), "priceType", s.getPriceType() == null ? null : s.getPriceType().name())).toList(),
                "products", products.findTop12ByOwnerIdAndStatusOrderByCreatedAtDesc(p.getUserId(), ProductStatus.PUBLISHED).stream()
                        .map(x -> m("id", x.getId(), "title", x.getTitle(), "price", x.getPrice())).toList(),
                "projects", projects.findByProfileIdAndStatus(p.getId(), ProfessionalProjectStatus.PUBLISHED).stream()
                        .map(x -> m("id", x.getId(), "title", x.getTitle(), "description", x.getDescription(), "completedOn", x.getCompletedOn(), "priceIndicative", x.getPriceIndicative(),
                                "location", x.getLocation(), "skillsUsed", x.getSkillsUsed(), "durationDays", x.getDurationDays(), "resultDescription", x.getResultDescription())).toList(),
                "beforeAfter", pairs.findByProfileIdOrderByCreatedAtDesc(p.getId()).stream()
                        .map(x -> m("id", x.getId(), "title", x.getTitle(), "description", x.getDescription(), "beforeFileId", x.getBeforeFileId(), "afterFileId", x.getAfterFileId(), "doneOn", x.getDoneOn())).toList(),
                "availabilities", availability.findByProfileIdAndActiveTrue(p.getId()).stream()
                        .map(a -> m("dayOfWeek", a.getDayOfWeek(), "startTime", a.getStartTime(), "endTime", a.getEndTime())).toList());
    }
}
