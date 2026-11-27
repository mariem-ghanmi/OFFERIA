// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.LoyaltyLevelRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class LoyaltyLevelCrudService extends CrudSupport<LoyaltyLevel, LoyaltyLevelInput, LoyaltyLevelResponse> {

    private static final EntityMeta META = new EntityMeta("LoyaltyLevel", "loyalty-levels", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of(), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "name", "minLifetimePoints", "sortOrder"), 500);

    private final LoyaltyLevelRepository repo;
    private final Ownership ownership;

    public LoyaltyLevelCrudService(LoyaltyLevelRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<LoyaltyLevel>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<LoyaltyLevel, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<LoyaltyLevel> specRepo() { return repo; }
    @Override protected LoyaltyLevel newEntity() { return new LoyaltyLevel(); }

    @Override
    protected void apply(LoyaltyLevel e, LoyaltyLevelInput r, boolean creating) {
        e.setName(r.name());
        e.setMinLifetimePoints(r.minLifetimePoints());
        e.setSortOrder(r.sortOrder());
    }

    @Override
    protected LoyaltyLevelResponse toResponse(LoyaltyLevel e, boolean full) {
        return new LoyaltyLevelResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getName(), e.getMinLifetimePoints(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(LoyaltyLevel e) { return null; }
    @Override protected void assignOwner(LoyaltyLevel e, Long userId) {  }
    @Override protected String statusOf(LoyaltyLevel e) { return null; }
    @Override protected void applyStatus(LoyaltyLevel e, String value) {  }
    @Override protected void countView(Long id) {  }
}
