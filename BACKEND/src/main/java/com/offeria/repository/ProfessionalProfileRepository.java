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

public interface ProfessionalProfileRepository extends JpaRepository<ProfessionalProfile, Long>, JpaSpecificationExecutor<ProfessionalProfile> {
    @Modifying
    @Query("update ProfessionalProfile x set x.viewCount = x.viewCount + 1 where x.id = :id")
    int incrementViews(@Param("id") Long id);

    Optional<ProfessionalProfile> findByUserId(Long userId);

    List<ProfessionalProfile> findByUserIdIn(Collection<Long> ids);

    Optional<ProfessionalProfile> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from ProfessionalProfile p where p.id = :id")
    Optional<ProfessionalProfile> lockById(@Param("id") Long id);
}
