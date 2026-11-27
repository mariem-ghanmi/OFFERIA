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

public interface UserSessionRepository extends JpaRepository<UserSession, Long>, JpaSpecificationExecutor<UserSession> {
    boolean existsByUserId(Long userId);

    boolean existsByUserIdAndDeviceHash(Long userId, String deviceHash);

    Optional<UserSession> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserIdAndRevokedAtIsNullAndExpiresAtAfter(Long userId, LocalDateTime now);

    List<UserSession> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastActiveAtDesc(Long userId, LocalDateTime now);

    @Modifying
    @Query("update UserSession s set s.revokedAt = :now, s.revokedReason = :reason where s.userId = :uid and s.revokedAt is null and s.id <> :except")
    int revokeAllExcept(@Param("uid") Long uid, @Param("except") Long except, @Param("now") LocalDateTime now, @Param("reason") String reason);

    long deleteByExpiresAtBefore(LocalDateTime t);
}
