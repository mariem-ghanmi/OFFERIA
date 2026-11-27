// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.DonationImageRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class DonationImageCrudService extends CrudSupport<DonationImage, DonationImageInput, DonationImageResponse> {

    private static final EntityMeta META = new EntityMeta("DonationImage", "donation-images", true, false, EntityMeta.Owner.PARENT, false, Set.of(), Set.of(), null, Set.of("donationId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "donationId", "fileId", "sortOrder"), 100);

    private final DonationImageRepository repo;
    private final Ownership ownership;

    public DonationImageCrudService(DonationImageRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<DonationImage>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<DonationImage, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<DonationImage> specRepo() { return repo; }
    @Override protected DonationImage newEntity() { return new DonationImage(); }

    @Override
    protected void apply(DonationImage e, DonationImageInput r, boolean creating) {
        e.setDonationId(r.donationId());
        e.setFileId(r.fileId());
        if (r.sortOrder() != null) e.setSortOrder(r.sortOrder());
    }

    @Override
    protected DonationImageResponse toResponse(DonationImage e, boolean full) {
        return new DonationImageResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getDonationId(), e.getFileId(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(DonationImage e) { return ownership.ownerOf("Donation", e.getDonationId()); }
    @Override protected void assignOwner(DonationImage e, Long userId) {  }
    @Override protected String statusOf(DonationImage e) { return null; }
    @Override protected void applyStatus(DonationImage e, String value) {  }
    @Override protected void countView(Long id) {  }
}
