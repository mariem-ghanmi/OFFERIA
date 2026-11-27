// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProductRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProductCrudService extends CrudSupport<Product, ProductInput, ProductResponse> {

    private static final EntityMeta META = new EntityMeta("Product", "products", true, false, EntityMeta.Owner.DIRECT, true, Set.of("PUBLISHED"), Set.of("DRAFT", "PUBLISHED", "UNPUBLISHED", "SOLD"), null, Set.of("ownerId", "categoryId", "subCategoryId", "itemCondition", "governorateId", "cityId", "deliveryMode", "status"), Set.of("price", "ratingAvg"), Set.of("title", "description"), Set.of("id", "createdAt", "updatedAt", "ownerId", "categoryId", "subCategoryId", "title", "description", "price", "itemCondition", "usageNote", "quantity", "governorateId", "cityId", "deliveryMode", "status", "viewCount", "ratingAvg", "ratingCount"), 100);

    private final ProductRepository repo;
    private final Ownership ownership;

    public ProductCrudService(ProductRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Product>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Product, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Product> specRepo() { return repo; }
    @Override protected Product newEntity() { return new Product(); }

    @Override
    protected void apply(Product e, ProductInput r, boolean creating) {
        e.setCategoryId(r.categoryId());
        e.setSubCategoryId(r.subCategoryId());
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setPrice(r.price());
        e.setItemCondition(r.itemCondition());
        e.setUsageNote(r.usageNote());
        if (creating) { e.setQuantity(r.quantity()); }
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
        e.setDeliveryMode(r.deliveryMode());
    }

    @Override
    protected ProductResponse toResponse(Product e, boolean full) {
        return new ProductResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getOwnerId(), e.getCategoryId(), e.getSubCategoryId(), e.getTitle(), e.getDescription(), e.getPrice(), e.getItemCondition(), e.getUsageNote(), e.getQuantity(), e.getGovernorateId(), e.getCityId(), e.getDeliveryMode(), e.getStatus(), e.getViewCount(), e.getRatingAvg(), e.getRatingCount());
    }

    @Override protected String ownerField() { return "ownerId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(Product e) { return e.getOwnerId(); }
    @Override protected void assignOwner(Product e, Long userId) { e.setOwnerId(userId); }
    @Override protected String statusOf(Product e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(Product e, String value) { e.setStatus(ProductStatus.valueOf(value)); }
    @Override protected void countView(Long id) { repo.incrementViews(id); }
}
