// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.CategoryRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class CategoryCrudService extends CrudSupport<Category, CategoryInput, CategoryResponse> {

    private static final EntityMeta META = new EntityMeta("Category", "categories", true, true, EntityMeta.Owner.NONE, false, Set.of(), Set.of(), null, Set.of("kind", "active"), Set.of(), Set.of("name"), Set.of("id", "createdAt", "updatedAt", "name", "slug", "icon", "kind", "active"), 500);

    private final CategoryRepository repo;
    private final Ownership ownership;

    public CategoryCrudService(CategoryRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Category>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Category, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Category> specRepo() { return repo; }
    @Override protected Category newEntity() { return new Category(); }

    @Override
    protected void apply(Category e, CategoryInput r, boolean creating) {
        e.setName(r.name());
        e.setSlug(r.slug());
        e.setIcon(r.icon());
        e.setKind(r.kind());
        if (r.active() != null) e.setActive(r.active());
    }

    @Override
    protected CategoryResponse toResponse(Category e, boolean full) {
        return new CategoryResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getName(), e.getSlug(), e.getIcon(), e.getKind(), e.getActive());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(Category e) { return null; }
    @Override protected void assignOwner(Category e, Long userId) {  }
    @Override protected String statusOf(Category e) { return null; }
    @Override protected void applyStatus(Category e, String value) {  }
    @Override protected void countView(Long id) {  }
}
