// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProfessionalProjectImageRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProfessionalProjectImageCrudService extends CrudSupport<ProfessionalProjectImage, ProfessionalProjectImageInput, ProfessionalProjectImageResponse> {

    private static final EntityMeta META = new EntityMeta("ProfessionalProjectImage", "pro/project-images", true, false, EntityMeta.Owner.PARENT, false, Set.of(), Set.of(), null, Set.of("projectId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "projectId", "fileId", "caption", "sortOrder"), 100);

    private final ProfessionalProjectImageRepository repo;
    private final Ownership ownership;

    public ProfessionalProjectImageCrudService(ProfessionalProjectImageRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProfessionalProjectImage>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProfessionalProjectImage, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProfessionalProjectImage> specRepo() { return repo; }
    @Override protected ProfessionalProjectImage newEntity() { return new ProfessionalProjectImage(); }

    @Override
    protected void apply(ProfessionalProjectImage e, ProfessionalProjectImageInput r, boolean creating) {
        e.setProjectId(r.projectId());
        e.setFileId(r.fileId());
        e.setCaption(r.caption());
        if (r.sortOrder() != null) e.setSortOrder(r.sortOrder());
    }

    @Override
    protected ProfessionalProjectImageResponse toResponse(ProfessionalProjectImage e, boolean full) {
        return new ProfessionalProjectImageResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProjectId(), e.getFileId(), e.getCaption(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(ProfessionalProjectImage e) { return ownership.ownerOf("ProfessionalProject", e.getProjectId()); }
    @Override protected void assignOwner(ProfessionalProjectImage e, Long userId) {  }
    @Override protected String statusOf(ProfessionalProjectImage e) { return null; }
    @Override protected void applyStatus(ProfessionalProjectImage e, String value) {  }
    @Override protected void countView(Long id) {  }
}
