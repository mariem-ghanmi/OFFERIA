// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.repository;

import com.offeria.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import com.offeria.enums.*;

public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {
    boolean existsByReviewerIdAndOperationTypeAndOperationId(Long reviewerId, ReviewOperationType type, Long operationId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.profileId = :pid and r.status = com.offeria.enums.ReviewStatus.PUBLISHED")
    Double avgByProfile(@Param("pid") Long pid);

    long countByProfileIdAndStatus(Long profileId, ReviewStatus status);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.serviceId = :sid and r.status = com.offeria.enums.ReviewStatus.PUBLISHED")
    Double avgByService(@Param("sid") Long sid);

    long countByServiceIdAndStatus(Long serviceId, ReviewStatus status);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.productId = :pid and r.status = com.offeria.enums.ReviewStatus.PUBLISHED")
    Double avgByProduct(@Param("pid") Long pid);

    long countByProductIdAndStatus(Long productId, ReviewStatus status);

    List<Review> findByReviewerId(Long reviewerId);
}
