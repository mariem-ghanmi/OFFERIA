// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProfessionalAvailabilityRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProfessionalAvailabilityCrudService extends CrudSupport<ProfessionalAvailability, ProfessionalAvailabilityInput, ProfessionalAvailabilityResponse> {

    private static final EntityMeta META = new EntityMeta("ProfessionalAvailability", "pro/availabilities", true, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "profileId", "dayOfWeek", "startTime", "endTime", "active"), 100);

    private final ProfessionalAvailabilityRepository repo;
    private final Ownership ownership;

    public ProfessionalAvailabilityCrudService(ProfessionalAvailabilityRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProfessionalAvailability>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProfessionalAvailability, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProfessionalAvailability> specRepo() { return repo; }
    @Override protected ProfessionalAvailability newEntity() { return new ProfessionalAvailability(); }

    @Override
    protected void apply(ProfessionalAvailability e, ProfessionalAvailabilityInput r, boolean creating) {
        e.setDayOfWeek(r.dayOfWeek());
        e.setStartTime(r.startTime());
        e.setEndTime(r.endTime());
        if (r.active() != null) e.setActive(r.active());
    }

    @Override
    protected ProfessionalAvailabilityResponse toResponse(ProfessionalAvailability e, boolean full) {
        return new ProfessionalAvailabilityResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getDayOfWeek(), e.getStartTime(), e.getEndTime(), e.getActive());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(ProfessionalAvailability e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(ProfessionalAvailability e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(ProfessionalAvailability e) { return null; }
    @Override protected void applyStatus(ProfessionalAvailability e, String value) {  }
    @Override protected void countView(Long id) {  }
}
