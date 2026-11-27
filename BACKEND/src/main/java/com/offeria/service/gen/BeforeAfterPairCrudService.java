// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.BeforeAfterPairRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class BeforeAfterPairCrudService extends CrudSupport<BeforeAfterPair, BeforeAfterPairInput, BeforeAfterPairResponse> {

    private static final EntityMeta META = new EntityMeta("BeforeAfterPair", "pro/before-after", true, false, EntityMeta.Owner.PROFILE, false, Set.of(), Set.of(), null, Set.of("profileId", "projectId", "categoryId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "profileId", "projectId", "beforeFileId", "afterFileId", "title", "description", "doneOn", "categoryId"), 100);

    private final BeforeAfterPairRepository repo;
    private final Ownership ownership;

    public BeforeAfterPairCrudService(BeforeAfterPairRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<BeforeAfterPair>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<BeforeAfterPair, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<BeforeAfterPair> specRepo() { return repo; }
    @Override protected BeforeAfterPair newEntity() { return new BeforeAfterPair(); }

    @Override
    protected void apply(BeforeAfterPair e, BeforeAfterPairInput r, boolean creating) {
        e.setProjectId(r.projectId());
        e.setBeforeFileId(r.beforeFileId());
        e.setAfterFileId(r.afterFileId());
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setDoneOn(r.doneOn());
        e.setCategoryId(r.categoryId());
    }

    @Override
    protected BeforeAfterPairResponse toResponse(BeforeAfterPair e, boolean full) {
        return new BeforeAfterPairResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProfileId(), e.getProjectId(), e.getBeforeFileId(), e.getAfterFileId(), e.getTitle(), e.getDescription(), e.getDoneOn(), e.getCategoryId());
    }

    @Override protected String ownerField() { return "profileId"; }
    @Override protected Long ownedValue(Long userId) { return ownership.profileIdOfUser(userId); }
    @Override protected Long ownerUserId(BeforeAfterPair e) { return ownership.ownerOfProfile(e.getProfileId()); }
    @Override protected void assignOwner(BeforeAfterPair e, Long userId) { e.setProfileId(ownership.requireProfileId(userId)); }
    @Override protected String statusOf(BeforeAfterPair e) { return null; }
    @Override protected void applyStatus(BeforeAfterPair e, String value) {  }
    @Override protected void countView(Long id) {  }
}
