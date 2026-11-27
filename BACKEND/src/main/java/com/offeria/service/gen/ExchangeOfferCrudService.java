// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ExchangeOfferRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ExchangeOfferCrudService extends CrudSupport<ExchangeOffer, ExchangeOfferInput, ExchangeOfferResponse> {

    private static final EntityMeta META = new EntityMeta("ExchangeOffer", "exchanges", true, false, EntityMeta.Owner.DIRECT, true, Set.of("OPEN"), Set.of("OPEN", "CANCELLED", "CLOSED"), null, Set.of("ownerId", "offeredProductId", "wantedCategoryId", "governorateId", "cityId", "status"), Set.of(), Set.of("title", "wantedDescription"), Set.of("id", "createdAt", "updatedAt", "ownerId", "offeredProductId", "title", "wantedDescription", "wantedCategoryId", "governorateId", "cityId", "status"), 100);

    private final ExchangeOfferRepository repo;
    private final Ownership ownership;

    public ExchangeOfferCrudService(ExchangeOfferRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ExchangeOffer>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ExchangeOffer, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ExchangeOffer> specRepo() { return repo; }
    @Override protected ExchangeOffer newEntity() { return new ExchangeOffer(); }

    @Override
    protected void apply(ExchangeOffer e, ExchangeOfferInput r, boolean creating) {
        e.setOfferedProductId(r.offeredProductId());
        e.setTitle(r.title());
        e.setWantedDescription(r.wantedDescription());
        e.setWantedCategoryId(r.wantedCategoryId());
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
    }

    @Override
    protected ExchangeOfferResponse toResponse(ExchangeOffer e, boolean full) {
        return new ExchangeOfferResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getOwnerId(), e.getOfferedProductId(), e.getTitle(), e.getWantedDescription(), e.getWantedCategoryId(), e.getGovernorateId(), e.getCityId(), e.getStatus());
    }

    @Override protected String ownerField() { return "ownerId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(ExchangeOffer e) { return e.getOwnerId(); }
    @Override protected void assignOwner(ExchangeOffer e, Long userId) { e.setOwnerId(userId); }
    @Override protected String statusOf(ExchangeOffer e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(ExchangeOffer e, String value) { e.setStatus(ExchangeOfferStatus.valueOf(value)); }
    @Override protected void countView(Long id) {  }
}
