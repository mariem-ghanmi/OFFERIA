// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProClientRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProClientCrudService extends CrudSupport<ProClient, ProClientInput, ProClientResponse> {

    private static final EntityMeta META = new EntityMeta("ProClient", "pro/clients", false, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId"), Set.of(), Set.of("name"), Set.of("id", "createdAt", "updatedAt", "profileId", "clientUserId", "name", "phone", "email", "note"), 100);

    private final ProClientRepository repo;
    private final Ownership ownership;

    public ProClientCrudService(ProClientRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProClient>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProClient, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProClient> specRepo() { return repo; }
    @Override protected ProClient newEntity() { return new ProClient(); }

    @Override
    protected void apply(ProClient e, ProClientInput r, boolean creating) {
        e.setName(r.name());
        e.setPhone(r.phone());
        e.setEmail(r.email());
        e.setNote(r.note());
    }

    @Override
    protected ProClientResponse toResponse(ProClient e, boolean full) {
        return new ProClientResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getClientUserId(), e.getName(), e.getPhone(), e.getEmail(), e.getNote());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(ProClient e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(ProClient e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(ProClient e) { return null; }
    @Override protected void applyStatus(ProClient e, String value) {  }
    @Override protected void countView(Long id) {  }
}
