// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.DonationRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class DonationCrudService extends CrudSupport<Donation, DonationInput, DonationResponse> {

    private static final EntityMeta META = new EntityMeta("Donation", "donations", true, false, EntityMeta.Owner.DIRECT, true, Set.of("AVAILABLE"), Set.of("AVAILABLE", "CANCELLED", "GIVEN"), null, Set.of("ownerId", "categoryId", "governorateId", "cityId", "status"), Set.of(), Set.of("title", "description"), Set.of("id", "createdAt", "updatedAt", "ownerId", "title", "description", "categoryId", "governorateId", "cityId", "availableUntil", "status"), 100);

    private final DonationRepository repo;
    private final Ownership ownership;

    public DonationCrudService(DonationRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Donation>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Donation, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Donation> specRepo() { return repo; }
    @Override protected Donation newEntity() { return new Donation(); }

    @Override
    protected void apply(Donation e, DonationInput r, boolean creating) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setCategoryId(r.categoryId());
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
        e.setAvailableUntil(r.availableUntil());
    }

    @Override
    protected DonationResponse toResponse(Donation e, boolean full) {
        return new DonationResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getOwnerId(), e.getTitle(), e.getDescription(), e.getCategoryId(), e.getGovernorateId(), e.getCityId(), e.getAvailableUntil(), e.getStatus());
    }

    @Override protected String ownerField() { return "ownerId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(Donation e) { return e.getOwnerId(); }
    @Override protected void assignOwner(Donation e, Long userId) { e.setOwnerId(userId); }
    @Override protected String statusOf(Donation e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(Donation e, String value) { e.setStatus(DonationStatus.valueOf(value)); }
    @Override protected void countView(Long id) {  }
}
