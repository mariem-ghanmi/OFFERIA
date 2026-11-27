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

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Modifying
    @Query("update Product x set x.viewCount = x.viewCount + 1 where x.id = :id")
    int incrementViews(@Param("id") Long id);

    List<Product> findTop12ByOwnerIdAndStatusOrderByCreatedAtDesc(Long ownerId, ProductStatus status);

    Page<Product> findByOwnerId(Long ownerId, Pageable p);

    List<Product> findByOwnerId(Long ownerId);

    long countByOwnerId(Long ownerId);

    long countByOwnerIdAndStatus(Long ownerId, ProductStatus status);

    long countByOwnerIdAndCreatedAtAfter(Long ownerId, LocalDateTime t);

    List<Product> findTop5ByOwnerIdOrderByViewCountDesc(Long ownerId);

    long countByStatus(ProductStatus status);
}
