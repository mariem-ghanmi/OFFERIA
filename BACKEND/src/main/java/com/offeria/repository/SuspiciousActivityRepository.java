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

public interface SuspiciousActivityRepository extends JpaRepository<SuspiciousActivity, Long>, JpaSpecificationExecutor<SuspiciousActivity> {
    Page<SuspiciousActivity> findByStatus(SuspiciousActivityStatus s, Pageable p);

    boolean existsByUserIdAndRuleCodeAndStatusAndCreatedAtAfter(Long userId, String rule, SuspiciousActivityStatus status, LocalDateTime t);

    long countByStatus(SuspiciousActivityStatus s);
}
