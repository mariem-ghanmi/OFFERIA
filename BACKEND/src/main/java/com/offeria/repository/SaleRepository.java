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

public interface SaleRepository extends JpaRepository<Sale, Long>, JpaSpecificationExecutor<Sale> {
    boolean existsByRefCode(String ref);

    Page<Sale> findByProfileIdAndSoldAtBetween(Long profileId, LocalDateTime from, LocalDateTime to, Pageable p);

    List<Sale> findByProfileIdAndSoldAtBetween(Long profileId, LocalDateTime from, LocalDateTime to);

    List<Sale> findByBuyerUserId(Long buyerUserId);
}
