// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.SubCategoryRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class SubCategoryCrudService extends CrudSupport<SubCategory, SubCategoryInput, SubCategoryResponse> {

    private static final EntityMeta META = new EntityMeta("SubCategory", "subcategories", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of("categoryId", "active"), Set.of(), Set.of("name"), Set.of("id", "createdAt", "updatedAt", "categoryId", "name", "slug", "active"), 500);

    private final SubCategoryRepository repo;
    private final Ownership ownership;

    public SubCategoryCrudService(SubCategoryRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<SubCategory>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<SubCategory, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<SubCategory> specRepo() { return repo; }
    @Override protected SubCategory newEntity() { return new SubCategory(); }

    @Override
    protected void apply(SubCategory e, SubCategoryInput r, boolean creating) {
        e.setCategoryId(r.categoryId());
        e.setName(r.name());
        e.setSlug(r.slug());
        if (r.active() != null) e.setActive(r.active());
    }

    @Override
    protected SubCategoryResponse toResponse(SubCategory e, boolean full) {
        return new SubCategoryResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getCategoryId(), e.getName(), e.getSlug(), e.getActive());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(SubCategory e) { return null; }
    @Override protected void assignOwner(SubCategory e, Long userId) {  }
    @Override protected String statusOf(SubCategory e) { return null; }
    @Override protected void applyStatus(SubCategory e, String value) {  }
    @Override protected void countView(Long id) {  }
}
