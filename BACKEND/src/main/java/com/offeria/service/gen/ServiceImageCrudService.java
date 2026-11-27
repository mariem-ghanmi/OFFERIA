// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ServiceImageRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ServiceImageCrudService extends CrudSupport<ServiceImage, ServiceImageInput, ServiceImageResponse> {

    private static final EntityMeta META = new EntityMeta("ServiceImage", "service-images", true, false, EntityMeta.Owner.PARENT, false, Set.of(), Set.of(), null, Set.of("serviceId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "serviceId", "fileId", "sortOrder"), 100);

    private final ServiceImageRepository repo;
    private final Ownership ownership;

    public ServiceImageCrudService(ServiceImageRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ServiceImage>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ServiceImage, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ServiceImage> specRepo() { return repo; }
    @Override protected ServiceImage newEntity() { return new ServiceImage(); }

    @Override
    protected void apply(ServiceImage e, ServiceImageInput r, boolean creating) {
        e.setServiceId(r.serviceId());
        e.setFileId(r.fileId());
        if (r.sortOrder() != null) e.setSortOrder(r.sortOrder());
    }

    @Override
    protected ServiceImageResponse toResponse(ServiceImage e, boolean full) {
        return new ServiceImageResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getServiceId(), e.getFileId(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(ServiceImage e) { return ownership.ownerOf("ServiceListing", e.getServiceId()); }
    @Override protected void assignOwner(ServiceImage e, Long userId) {  }
    @Override protected String statusOf(ServiceImage e) { return null; }
    @Override protected void applyStatus(ServiceImage e, String value) {  }
    @Override protected void countView(Long id) {  }
}
