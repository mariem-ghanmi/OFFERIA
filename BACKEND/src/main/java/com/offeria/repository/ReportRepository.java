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

public interface ReportRepository extends JpaRepository<Report, Long>, JpaSpecificationExecutor<Report> {
    Page<Report> findByStatus(ReportStatus s, Pageable p);

    boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatusIn(Long reporterId, ReportTargetType t, Long id, Collection<ReportStatus> s);

    @Query("select count(distinct r.reporterId) from Report r where r.targetType = :t and r.targetId = :id and r.createdAt >= :since")
    long distinctReporters(@Param("t") ReportTargetType t, @Param("id") Long id, @Param("since") LocalDateTime since);

    List<Report> findByReporterIdOrderByCreatedAtDesc(Long reporterId);

    long countByStatus(ReportStatus status);
}
