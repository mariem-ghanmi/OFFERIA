// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.UnavailablePeriodRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class UnavailablePeriodCrudService extends CrudSupport<UnavailablePeriod, UnavailablePeriodInput, UnavailablePeriodResponse> {

    private static final EntityMeta META = new EntityMeta("UnavailablePeriod", "pro/unavailable-periods", true, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "profileId", "startAt", "endAt", "reason"), 100);

    private final UnavailablePeriodRepository repo;
    private final Ownership ownership;

    public UnavailablePeriodCrudService(UnavailablePeriodRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<UnavailablePeriod>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<UnavailablePeriod, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<UnavailablePeriod> specRepo() { return repo; }
    @Override protected UnavailablePeriod newEntity() { return new UnavailablePeriod(); }

    @Override
    protected void apply(UnavailablePeriod e, UnavailablePeriodInput r, boolean creating) {
        e.setStartAt(r.startAt());
        e.setEndAt(r.endAt());
        e.setReason(r.reason());
    }

    @Override
    protected UnavailablePeriodResponse toResponse(UnavailablePeriod e, boolean full) {
        return new UnavailablePeriodResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getStartAt(), e.getEndAt(), e.getReason());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(UnavailablePeriod e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(UnavailablePeriod e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(UnavailablePeriod e) { return null; }
    @Override protected void applyStatus(UnavailablePeriod e, String value) {  }
    @Override protected void countView(Long id) {  }
}
