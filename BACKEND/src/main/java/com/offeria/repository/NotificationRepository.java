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

public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {
    Page<Notification> findByUserId(Long userId, Pageable p);

    Page<Notification> findByUserIdAndReadAtIsNull(Long userId, Pageable p);

    long countByUserIdAndReadAtIsNull(Long userId);

    @Modifying
    @Query("update Notification n set n.readAt = :now where n.userId = :uid and n.readAt is null")
    int markAllRead(@Param("uid") Long uid, @Param("now") LocalDateTime now);

    List<Notification> findByUserId(Long userId);
}
