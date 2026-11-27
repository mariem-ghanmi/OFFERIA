// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.SearchRequestRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class SearchRequestCrudService extends CrudSupport<SearchRequest, SearchRequestInput, SearchRequestResponse> {

    private static final EntityMeta META = new EntityMeta("SearchRequest", "requests", true, false, EntityMeta.Owner.DIRECT, true, Set.of("OPEN"), Set.of("OPEN", "CLOSED"), null, Set.of("ownerId", "categoryId", "subCategoryId", "governorateId", "cityId", "needType", "urgent", "status"), Set.of("budgetMin"), Set.of("title", "description"), Set.of("id", "createdAt", "updatedAt", "ownerId", "title", "description", "categoryId", "subCategoryId", "budgetMin", "budgetMax", "governorateId", "cityId", "needType", "urgent", "expiresAt", "status", "viewCount"), 100);

    private final SearchRequestRepository repo;
    private final Ownership ownership;

    public SearchRequestCrudService(SearchRequestRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<SearchRequest>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<SearchRequest, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<SearchRequest> specRepo() { return repo; }
    @Override protected SearchRequest newEntity() { return new SearchRequest(); }

    @Override
    protected void apply(SearchRequest e, SearchRequestInput r, boolean creating) {
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setCategoryId(r.categoryId());
        e.setSubCategoryId(r.subCategoryId());
        e.setBudgetMin(r.budgetMin());
        e.setBudgetMax(r.budgetMax());
        e.setGovernorateId(r.governorateId());
        e.setCityId(r.cityId());
        e.setNeedType(r.needType());
        if (r.urgent() != null) e.setUrgent(r.urgent());
        e.setExpiresAt(r.expiresAt());
    }

    @Override
    protected SearchRequestResponse toResponse(SearchRequest e, boolean full) {
        return new SearchRequestResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getOwnerId(), e.getTitle(), e.getDescription(), e.getCategoryId(), e.getSubCategoryId(), e.getBudgetMin(), e.getBudgetMax(), e.getGovernorateId(), e.getCityId(), e.getNeedType(), e.getUrgent(), e.getExpiresAt(), e.getStatus(), e.getViewCount());
    }

    @Override protected String ownerField() { return "ownerId"; }
    @Override protected Long ownedValue(Long userId) { return userId; }
    @Override protected Long ownerUserId(SearchRequest e) { return e.getOwnerId(); }
    @Override protected void assignOwner(SearchRequest e, Long userId) { e.setOwnerId(userId); }
    @Override protected String statusOf(SearchRequest e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(SearchRequest e, String value) { e.setStatus(SearchRequestStatus.valueOf(value)); }
    @Override protected void countView(Long id) { repo.incrementViews(id); }
}
