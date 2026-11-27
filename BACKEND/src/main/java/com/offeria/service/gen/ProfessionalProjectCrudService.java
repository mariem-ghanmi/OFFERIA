// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProfessionalProjectRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProfessionalProjectCrudService extends CrudSupport<ProfessionalProject, ProfessionalProjectInput, ProfessionalProjectResponse> {

    private static final EntityMeta META = new EntityMeta("ProfessionalProject", "pro/projects", true, false, EntityMeta.Owner.PROFILE, true, Set.of("PUBLISHED"), Set.of("PUBLISHED", "HIDDEN"), null, Set.of("profileId", "categoryId", "status"), Set.of(), Set.of("title", "description", "location"), Set.of("id", "createdAt", "updatedAt", "profileId", "title", "description", "categoryId", "completedOn", "priceIndicative", "location", "skillsUsed", "durationDays", "resultDescription", "status", "viewCount"), 100);

    private final ProfessionalProjectRepository repo;
    private final Ownership ownership;

    public ProfessionalProjectCrudService(ProfessionalProjectRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProfessionalProject>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProfessionalProject, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProfessionalProject> specRepo() { return repo; }
    @Override protected ProfessionalProject newEntity() { return new ProfessionalProject(); }

    @Override
    protected void apply(ProfessionalProject e, ProfessionalProjectInput r, boolean creating) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setCategoryId(r.categoryId());
        e.setCompletedOn(r.completedOn());
        e.setPriceIndicative(r.priceIndicative());
        e.setLocation(r.location());
        e.setSkillsUsed(r.skillsUsed());
        e.setDurationDays(r.durationDays());
        e.setResultDescription(r.resultDescription());
    }

    @Override
    protected ProfessionalProjectResponse toResponse(ProfessionalProject e, boolean full) {
        return new ProfessionalProjectResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getTitle(), e.getDescription(), e.getCategoryId(), e.getCompletedOn(), e.getPriceIndicative(), e.getLocation(), e.getSkillsUsed(), e.getDurationDays(), e.getResultDescription(), e.getStatus(), e.getViewCount());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(ProfessionalProject e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(ProfessionalProject e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(ProfessionalProject e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(ProfessionalProject e, String value) { e.setStatus(ProfessionalProjectStatus.valueOf(value)); }
    @Override protected void countView(Long id) { repo.incrementViews(id); }
}
