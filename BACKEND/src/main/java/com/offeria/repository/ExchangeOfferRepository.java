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

public interface ExchangeOfferRepository extends JpaRepository<ExchangeOffer, Long>, JpaSpecificationExecutor<ExchangeOffer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from ExchangeOffer e where e.id = :id")
    Optional<ExchangeOffer> findByIdForUpdate(@Param("id") Long id);

    List<ExchangeOffer> findByOwnerId(Long ownerId);
}
