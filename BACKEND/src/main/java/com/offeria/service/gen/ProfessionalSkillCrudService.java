// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProfessionalSkillRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProfessionalSkillCrudService extends CrudSupport<ProfessionalSkill, ProfessionalSkillInput, ProfessionalSkillResponse> {

    private static final EntityMeta META = new EntityMeta("ProfessionalSkill", "pro/skills", true, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "profileId", "name"), 100);

    private final ProfessionalSkillRepository repo;
    private final Ownership ownership;

    public ProfessionalSkillCrudService(ProfessionalSkillRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProfessionalSkill>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProfessionalSkill, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProfessionalSkill> specRepo() { return repo; }
    @Override protected ProfessionalSkill newEntity() { return new ProfessionalSkill(); }

    @Override
    protected void apply(ProfessionalSkill e, ProfessionalSkillInput r, boolean creating) {
        e.setName(r.name());
    }

    @Override
    protected ProfessionalSkillResponse toResponse(ProfessionalSkill e, boolean full) {
        return new ProfessionalSkillResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getName());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(ProfessionalSkill e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(ProfessionalSkill e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(ProfessionalSkill e) { return null; }
    @Override protected void applyStatus(ProfessionalSkill e, String value) {  }
    @Override protected void countView(Long id) {  }
}
