// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ProductImageRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ProductImageCrudService extends CrudSupport<ProductImage, ProductImageInput, ProductImageResponse> {

    private static final EntityMeta META = new EntityMeta("ProductImage", "product-images", true, false, EntityMeta.Owner.PARENT, false, Set.of(), Set.of(), null, Set.of("productId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "productId", "fileId", "sortOrder"), 100);

    private final ProductImageRepository repo;
    private final Ownership ownership;

    public ProductImageCrudService(ProductImageRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<ProductImage>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<ProductImage, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<ProductImage> specRepo() { return repo; }
    @Override protected ProductImage newEntity() { return new ProductImage(); }

    @Override
    protected void apply(ProductImage e, ProductImageInput r, boolean creating) {
        e.setProductId(r.productId());
        e.setFileId(r.fileId());
        if (r.sortOrder() != null) e.setSortOrder(r.sortOrder());
    }

    @Override
    protected ProductImageResponse toResponse(ProductImage e, boolean full) {
        return new ProductImageResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getProductId(), e.getFileId(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(ProductImage e) { return ownership.ownerOf("Product", e.getProductId()); }
    @Override protected void assignOwner(ProductImage e, Long userId) {  }
    @Override protected String statusOf(ProductImage e) { return null; }
    @Override protected void applyStatus(ProductImage e, String value) {  }
    @Override protected void countView(Long id) {  }
}
