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

public interface ReservationRepository extends JpaRepository<Reservation, Long>, JpaSpecificationExecutor<Reservation> {
    List<Reservation> findByProfileIdAndStatusInAndStartAtLessThanAndEndAtGreaterThan(Long profileId, Collection<ReservationStatus> st, LocalDateTime end, LocalDateTime start);

    long countByClientIdAndStatus(Long clientId, ReservationStatus status);

    long countByProfileIdAndStatus(Long profileId, ReservationStatus status);

    long countByProfileId(Long profileId);

    Page<Reservation> findByClientId(Long clientId, Pageable p);

    Page<Reservation> findByClientIdAndStatus(Long clientId, ReservationStatus s, Pageable p);

    Page<Reservation> findByProfileId(Long profileId, Pageable p);

    Page<Reservation> findByProfileIdAndStatus(Long profileId, ReservationStatus s, Pageable p);

    List<Reservation> findByProfileIdAndStartAtBetweenOrderByStartAt(Long profileId, LocalDateTime from, LocalDateTime to);

    List<Reservation> findByClientId(Long clientId);
}
