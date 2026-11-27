// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.GovernorateRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class GovernorateCrudService extends CrudSupport<Governorate, GovernorateInput, GovernorateResponse> {

    private static final EntityMeta META = new EntityMeta("Governorate", "governorates", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of(), Set.of(), Set.of("name"), Set.of("id", "createdAt", "updatedAt", "name"), 500);

    private final GovernorateRepository repo;
    private final Ownership ownership;

    public GovernorateCrudService(GovernorateRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Governorate>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Governorate, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Governorate> specRepo() { return repo; }
    @Override protected Governorate newEntity() { return new Governorate(); }

    @Override
    protected void apply(Governorate e, GovernorateInput r, boolean creating) {
        e.setName(r.name());
    }

    @Override
    protected GovernorateResponse toResponse(Governorate e, boolean full) {
        return new GovernorateResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getName());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(Governorate e) { return null; }
    @Override protected void assignOwner(Governorate e, Long userId) {  }
    @Override protected String statusOf(Governorate e) { return null; }
    @Override protected void applyStatus(Governorate e, String value) {  }
    @Override protected void countView(Long id) {  }
}
