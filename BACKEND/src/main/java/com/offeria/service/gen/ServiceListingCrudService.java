// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ServiceListingRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ServiceListingCrudService extends CrudSupport<ServiceListing, ServiceListingInput, ServiceListingResponse> {

    private static final EntityMeta META = new EntityMeta("ServiceListing", "services", true, false, EntityMeta.Owner.DIRECT, true, Set.of("PUBLISHED"), Set.of("DRAFT", "PUBLISHED", "UNPUBLISHED"), null, Set.of("ownerId", "categoryId", "subCategoryId", "priceType", "governorateId", "cityId", "status"), Set.of("price", "ratingAvg"), Set.of("title", "description"), Set.of("id", "createdAt", "updatedAt", "ownerId", "categoryId", "subCategoryId", "title", "description", "priceType", "price", "governorateId", "cityId", "serviceZone", "estimatedDurationMin", "status", "viewCount", "ratingAvg", "ratingCount"), 100);

    private final ServiceListingRepository repo;
    private final Ownership ownership;

    public ServiceListingCrudService(ServiceListingRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ServiceListing>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ServiceListing, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ServiceListing> specRepo() { return repo; }
    @Override protected ServiceListing newEntity() { return new ServiceListing(); }

    @Override
    protected void apply(ServiceListing e, ServiceListingInput r, boolean creating) {
        e.setCategoryId(r.categoryId());
        e.setSubCategoryId(r.subCategoryId());
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setPriceType(r.priceType());
        e.setPrice(r.price());
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
        e.setServiceZone(r.serviceZone());
        e.setEstimatedDurationMin(r.estimatedDurationMin());
    }

    @Override
    protected ServiceListingResponse toResponse(ServiceListing e, boolean full) {
        return new ServiceListingResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getOwnerId(), e.getCategoryId(), e.getSubCategoryId(), e.getTitle(), e.getDescription(), e.getPriceType(), e.getPrice(), e.getGovernorateId(), e.getCityId(), e.getServiceZone(), e.getEstimatedDurationMin(), e.getStatus(), e.getViewCount(), e.getRatingAvg(), e.getRatingCount());
    }

    @Override protected String ownerField() { return "ownerId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(ServiceListing e) { return e.getOwnerId(); }
    @Override protected void assignOwner(ServiceListing e, Long userId) { e.setOwnerId(userId); }
    @Override protected String statusOf(ServiceListing e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(ServiceListing e, String value) { e.setStatus(ServiceListingStatus.valueOf(value)); }
    @Override protected void countView(Long id) { repo.incrementViews(id); }
}
