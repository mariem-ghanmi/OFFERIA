// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProfessionalProfileRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProfessionalProfileCrudService extends CrudSupport<ProfessionalProfile, ProfessionalProfileInput, ProfessionalProfileResponse> {

    private static final EntityMeta META = new EntityMeta("ProfessionalProfile", "pro/profiles", true, false, EntityMeta.Owner.DIRECT, false, Set.of(), Set.of(), "active", Set.of("userId", "categoryId", "governorateId", "cityId", "active", "verified"), Set.of("ratingAvg"), Set.of("displayName", "headline", "description", "serviceZone"), Set.of("id", "createdAt", "updatedAt", "userId", "slug", "displayName", "headline", "description", "categoryId", "experienceYears", "governorateId", "cityId", "serviceZone", "contactPhone", "contactEmail", "showContact", "active", "verified", "ratingAvg", "ratingCount", "viewCount"), 100);

    private final ProfessionalProfileRepository repo;
    private final Ownership ownership;

    public ProfessionalProfileCrudService(ProfessionalProfileRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProfessionalProfile>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProfessionalProfile, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProfessionalProfile> specRepo() { return repo; }
    @Override protected ProfessionalProfile newEntity() { return new ProfessionalProfile(); }

    @Override
    protected void apply(ProfessionalProfile e, ProfessionalProfileInput r, boolean creating) {
        e.setDisplayName(r.displayName());
        e.setHeadline(r.headline());
        e.setDescription(r.description());
        e.setCategoryId(r.categoryId());
        e.setExperienceYears(r.experienceYears());
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
        e.setServiceZone(r.serviceZone());
        e.setContactPhone(r.contactPhone());
        e.setContactEmail(r.contactEmail());
        if (r.showContact() != null) e.setShowContact(r.showContact());
        if (r.active() != null) e.setActive(r.active());
    }

    @Override
    protected ProfessionalProfileResponse toResponse(ProfessionalProfile e, boolean full) {
        return new ProfessionalProfileResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getUserId(), e.getSlug(), e.getDisplayName(), e.getHeadline(), e.getDescription(), e.getCategoryId(), e.getExperienceYears(), e.getGovernorateId(), e.getCityId(), e.getServiceZone(), (full || Boolean.TRUE.equals(e.getShowContact())) ? e.getContactPhone() : null, (full || Boolean.TRUE.equals(e.getShowContact())) ? e.getContactEmail() : null, e.getShowContact(), e.getActive(), e.getVerified(), e.getRatingAvg(), e.getRatingCount(), e.getViewCount());
    }

    @Override protected String ownerField() { return "userId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(ProfessionalProfile e) { return e.getUserId(); }
    @Override protected void assignOwner(ProfessionalProfile e, Long userId) { e.setUserId(userId); }
    @Override protected String statusOf(ProfessionalProfile e) { return null; }
    @Override protected void applyStatus(ProfessionalProfile e, String value) {  }
    @Override protected void countView(Long id) { repo.incrementViews(id); }
}
