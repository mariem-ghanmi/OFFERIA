// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.CityRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class CityCrudService extends CrudSupport<City, CityInput, CityResponse> {

    private static final EntityMeta META = new EntityMeta("City", "cities", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of("governorateId"), Set.of(), Set.of("name"), Set.of("id", "createdAt", "updatedAt", "governorateId", "name"), 500);

    private final CityRepository repo;
    private final Ownership ownership;

    public CityCrudService(CityRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<City>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<City, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<City> specRepo() { return repo; }
    @Override protected City newEntity() { return new City(); }

    @Override
    protected void apply(City e, CityInput r, boolean creating) {
        e.setGovernorateId(r.governorateId());
        e.setName(r.name());
    }

    @Override
    protected CityResponse toResponse(City e, boolean full) {
        return new CityResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getGovernorateId(), e.getName());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(City e) { return null; }
    @Override protected void assignOwner(City e, Long userId) {  }
    @Override protected String statusOf(City e) { return null; }
    @Override protected void applyStatus(City e, String value) {  }
    @Override protected void countView(Long id) {  }
}
