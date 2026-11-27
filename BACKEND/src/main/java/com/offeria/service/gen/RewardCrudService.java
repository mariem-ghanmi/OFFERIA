// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.RewardRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class RewardCrudService extends CrudSupport<Reward, RewardInput, RewardResponse> {

    private static final EntityMeta META = new EntityMeta("Reward", "rewards", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of("active"), Set.of(), Set.of("title"), Set.of("id", "createdAt", "updatedAt", "title", "description", "costPoints", "stock", "conditions", "minLevel", "active"), 500);

    private final RewardRepository repo;
    private final Ownership ownership;

    public RewardCrudService(RewardRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Reward>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Reward, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Reward> specRepo() { return repo; }
    @Override protected Reward newEntity() { return new Reward(); }

    @Override
    protected void apply(Reward e, RewardInput r, boolean creating) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setCostPoints(r.costPoints());
        e.setStock(r.stock());
        e.setConditions(r.conditions());
        if (r.minLevel() != null) e.setMinLevel(r.minLevel());
        if (r.active() != null) e.setActive(r.active());
    }

    @Override
    protected RewardResponse toResponse(Reward e, boolean full) {
        return new RewardResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getTitle(), e.getDescription(), e.getCostPoints(), e.getStock(), e.getConditions(), e.getMinLevel(), e.getActive());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(Reward e) { return null; }
    @Override protected void assignOwner(Reward e, Long userId) {  }
    @Override protected String statusOf(Reward e) { return null; }
    @Override protected void applyStatus(Reward e, String value) {  }
    @Override protected void countView(Long id) {  }
}
