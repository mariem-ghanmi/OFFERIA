// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.entity;

import jakarta.persistence.*;
import com.offeria.enums.ReviewOperationType;
import com.offeria.enums.ReviewStatus;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "reviews")
public class Review extends BaseEntity {

    @Column(name = "reviewer_id", nullable = false)
    private Long reviewerId;

    @Column(name = "profile_id", nullable = false)
    private Long profileId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "product_id")
    private Long productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 30)
    private ReviewOperationType operationType;

    @Column(name = "operation_id", nullable = false)
    private Long operationId;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "comment_text")
    private String commentText;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ReviewStatus status = ReviewStatus.PUBLISHED;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "pro_reply")
    private String proReply;

    @Column(name = "pro_replied_at")
    private LocalDateTime proRepliedAt;

    @Column(name = "verified", nullable = false)
    private Boolean verified = Boolean.TRUE;

    public Long getReviewerId() { return reviewerId; }
    public void setReviewerId(Long reviewerId) { this.reviewerId = reviewerId; }
    public Long getProfileId() { return profileId; }
    public void setProfileId(Long profileId) { this.profileId = profileId; }
    public Long getServiceId() { return serviceId; }
    public void setServiceId(Long serviceId) { this.serviceId = serviceId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public ReviewOperationType getOperationType() { return operationType; }
    public void setOperationType(ReviewOperationType operationType) { this.operationType = operationType; }
    public Long getOperationId() { return operationId; }
    public void setOperationId(Long operationId) { this.operationId = operationId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getCommentText() { return commentText; }
    public void setCommentText(String commentText) { this.commentText = commentText; }
    public ReviewStatus getStatus() { return status; }
    public void setStatus(ReviewStatus status) { this.status = status; }
    public String getProReply() { return proReply; }
    public void setProReply(String proReply) { this.proReply = proReply; }
    public LocalDateTime getProRepliedAt() { return proRepliedAt; }
    public void setProRepliedAt(LocalDateTime proRepliedAt) { this.proRepliedAt = proRepliedAt; }
    public Boolean getVerified() { return verified; }
    public void setVerified(Boolean verified) { this.verified = verified; }
}
