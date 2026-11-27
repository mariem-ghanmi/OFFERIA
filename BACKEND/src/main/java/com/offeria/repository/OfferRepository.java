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

public interface OfferRepository extends JpaRepository<Offer, Long>, JpaSpecificationExecutor<Offer> {
    List<Offer> findByRequestId(Long requestId);

    List<Offer> findByRequestIdIn(Collection<Long> ids);

    List<Offer> findByRequestIdAndStatus(Long requestId, OfferStatus status);

    Page<Offer> findBySenderId(Long senderId, Pageable p);

    List<Offer> findBySenderId(Long senderId);

    boolean existsByRequestIdAndSenderIdAndStatus(Long requestId, Long senderId, OfferStatus status);

    long countBySenderId(Long senderId);

    long countByRequestIdIn(Collection<Long> ids);

    List<Offer> findByStatusAndValidUntilBefore(OfferStatus status, LocalDate d);
}
