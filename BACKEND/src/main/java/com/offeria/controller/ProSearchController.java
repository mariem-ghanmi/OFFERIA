package com.offeria.controller;

import com.offeria.dto.PageResponse;
import com.offeria.entity.ProfessionalProfile;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

/** Recherche géographique et par compétences des professionnels (SQL standard, sans moteur externe ni IA). */
@RestController
@Tag(name = "Recherche professionnels")
public class ProSearchController {
    public record ProCard(Long id, String slug, String displayName, String headline, Long categoryId, Long governorateId, Long cityId, String serviceZone,
                          boolean verified, BigDecimal ratingAvg, Integer ratingCount, Integer experienceYears) {}

    private final EntityManager em;

    public ProSearchController(EntityManager em) { this.em = em; }

    @GetMapping("/api/pro/search")
    public PageResponse<ProCard> search(@RequestParam(required = false) String q, @RequestParam(required = false) Long categoryId,
                                        @RequestParam(required = false) Long governorateId, @RequestParam(required = false) Long cityId,
                                        @RequestParam(required = false) Boolean verified, @RequestParam(required = false) BigDecimal minRating,
                                        @RequestParam(required = false) String skill, @RequestParam(required = false) Integer availableDay,
                                        @RequestParam(defaultValue = "rating") String sort, @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "12") int size) {
        StringBuilder w = new StringBuilder(" where p.active = true");
        Map<String, Object> params = new HashMap<>();
        if (q != null && !q.isBlank()) {
            w.append(" and (lower(p.displayName) like :q or lower(p.headline) like :q or lower(p.description) like :q or lower(p.serviceZone) like :q"
                    + " or exists (select 1 from ServiceListing s where s.ownerId = p.userId and s.status = com.offeria.enums.ServiceListingStatus.PUBLISHED and lower(s.title) like :q))");
            params.put("q", "%" + escape(q.trim().toLowerCase(Locale.ROOT)) + "%");
        }
        if (skill != null && !skill.isBlank()) {
            w.append(" and exists (select 1 from ProfessionalSkill k where k.profileId = p.id and lower(k.name) like :skill)");
            params.put("skill", "%" + escape(skill.trim().toLowerCase(Locale.ROOT)) + "%");
        }
        if (categoryId != null) { w.append(" and p.categoryId = :cat"); params.put("cat", categoryId); }
        if (governorateId != null) { w.append(" and p.governorateId = :gov"); params.put("gov", governorateId); }
        if (cityId != null) { w.append(" and p.cityId = :city"); params.put("city", cityId); }
        if (Boolean.TRUE.equals(verified)) w.append(" and p.verified = true");
        if (minRating != null) { w.append(" and p.ratingAvg >= :minRating"); params.put("minRating", minRating); }
        if (availableDay != null && availableDay >= 1 && availableDay <= 7) {
            w.append(" and exists (select 1 from ProfessionalAvailability a where a.profileId = p.id and a.active = true and a.dayOfWeek = :day)");
            params.put("day", availableDay);
        }
        String order = switch (sort) {
            case "recent" -> " order by p.createdAt desc";
            case "views" -> " order by p.viewCount desc";
            case "experience" -> " order by p.experienceYears desc";
            default -> " order by p.ratingAvg desc, p.ratingCount desc";
        };
        int s = Math.min(50, Math.max(1, size)), pg = Math.max(0, page);
        TypedQuery<Long> cnt = em.createQuery("select count(p) from ProfessionalProfile p" + w, Long.class);
        TypedQuery<ProfessionalProfile> qy = em.createQuery("select p from ProfessionalProfile p" + w + order + ", p.id desc", ProfessionalProfile.class);
        params.forEach((k, v) -> { cnt.setParameter(k, v); qy.setParameter(k, v); });
        qy.setFirstResult(pg * s).setMaxResults(s);
        List<ProCard> items = qy.getResultList().stream().map(p -> new ProCard(p.getId(), p.getSlug(), p.getDisplayName(), p.getHeadline(), p.getCategoryId(),
                p.getGovernorateId(), p.getCityId(), p.getServiceZone(), Boolean.TRUE.equals(p.getVerified()), p.getRatingAvg(), p.getRatingCount(), p.getExperienceYears())).toList();
        return PageResponse.of(new PageImpl<>(items, PageRequest.of(pg, s), cnt.getSingleResult()), x -> x);
    }

    private static String escape(String s) { return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_"); }
}
