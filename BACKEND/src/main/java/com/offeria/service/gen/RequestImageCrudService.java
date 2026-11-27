// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.RequestImageRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class RequestImageCrudService extends CrudSupport<RequestImage, RequestImageInput, RequestImageResponse> {

    private static final EntityMeta META = new EntityMeta("RequestImage", "request-images", true, false, EntityMeta.Owner.PARENT, false, Set.of(), Set.of(), null, Set.of("requestId"), Set.of(), Set.of(), Set.of("id", "createdAt", "updatedAt", "requestId", "fileId", "sortOrder"), 100);

    private final RequestImageRepository repo;
    private final Ownership ownership;

    public RequestImageCrudService(RequestImageRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<RequestImage>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<RequestImage, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<RequestImage> specRepo() { return repo; }
    @Override protected RequestImage newEntity() { return new RequestImage(); }

    @Override
    protected void apply(RequestImage e, RequestImageInput r, boolean creating) {
        e.setRequestId(r.requestId());
        e.setFileId(r.fileId());
        if (r.sortOrder() != null) e.setSortOrder(r.sortOrder());
    }

    @Override
    protected RequestImageResponse toResponse(RequestImage e, boolean full) {
        return new RequestImageResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getRequestId(), e.getFileId(), e.getSortOrder());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(RequestImage e) { return ownership.ownerOf("SearchRequest", e.getRequestId()); }
    @Override protected void assignOwner(RequestImage e, Long userId) {  }
    @Override protected String statusOf(RequestImage e) { return null; }
    @Override protected void applyStatus(RequestImage e, String value) {  }
    @Override protected void countView(Long id) {  }
}
