// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.service.gen;

import com.offeria.dto.gen.*;
import com.offeria.entity.*;
import com.offeria.enums.*;
import com.offeria.repository.ReviewRepository;
import com.offeria.service.*;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.*;
import java.util.Set;

@Service
public class ReviewCrudService extends CrudSupport<Review, ReviewInput, ReviewResponse> {

    private static final EntityMeta META = new EntityMeta("Review", "reviews", true, false, EntityMeta.Owner.NONE, true, Set.of("PUBLISHED"), Set.of(), null, Set.of("profileId", "serviceId", "productId", "rating", "status"), Set.of("rating"), Set.of(), Set.of("id", "createdAt", "updatedAt", "reviewerId", "profileId", "serviceId", "productId", "operationType", "operationId", "rating", "commentText", "status", "proReply", "proRepliedAt", "verified"), 100);

    private final ReviewRepository repo;
    private final Ownership ownership;

    public ReviewCrudService(ReviewRepository repo, Ownership ownership, AdminAudit audit,
                          ObjectProvider<CrudHook<Review>> hooks) {
        super(META, audit, hooks.orderedStream().toList());
        this.repo = repo;
        this.ownership = ownership;
    }

    @Override protected JpaRepository<Review, Long> repo() { return repo; }
    @Override protected JpaSpecificationExecutor<Review> specRepo() { return repo; }
    @Override protected Review newEntity() { return new Review(); }

    @Override
    protected void apply(Review e, ReviewInput r, boolean creating) {
        e.setReviewerId(r.reviewerId());
        e.setProfileId(r.profileId());
        e.setServiceId(r.serviceId());
        e.setProductId(r.productId());
        e.setOperationType(r.operationType());
        e.setOperationId(r.operationId());
        e.setRating(r.rating());
        e.setCommentText(r.commentText());
        if (r.status() != null) e.setStatus(r.status());
        e.setProReply(r.proReply());
        e.setProRepliedAt(r.proRepliedAt());
        if (r.verified() != null) e.setVerified(r.verified());
    }

    @Override
    protected ReviewResponse toResponse(Review e, boolean full) {
        return new ReviewResponse(e.getId(), e.getCreatedAt(), e.getUpdatedAt(), e.getReviewerId(), e.getProfileId(), e.getServiceId(), e.getProductId(), e.getOperationType(), e.getOperationId(), e.getRating(), e.getCommentText(), e.getStatus(), e.getProReply(), e.getProRepliedAt(), e.getVerified());
    }

    @Override protected String ownerField() { return null; }
    @Override protected Long ownedValue(Long userId) { return null; }
    @Override protected Long ownerUserId(Review e) { return null; }
    @Override protected void assignOwner(Review e, Long userId) {  }
    @Override protected String statusOf(Review e) { return e.getStatus() == null ? null : e.getStatus().name(); }
    @Override protected void applyStatus(Review e, String value) { e.setStatus(ReviewStatus.valueOf(value)); }
    @Override protected void countView(Long id) {  }
}
