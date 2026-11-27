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

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long>, JpaSpecificationExecutor<RefreshToken> {
    Optional<RefreshToken> findByTokenHash(String hash);

    @Modifying
    @Query("update RefreshToken t set t.revokedAt = :now where t.sessionId = :sid and t.revokedAt is null")
    int revokeBySession(@Param("sid") Long sid, @Param("now") LocalDateTime now);

    @Modifying
    @Query("update RefreshToken t set t.revokedAt = :now where t.userId = :uid and t.revokedAt is null and t.sessionId <> :except")
    int revokeAllExcept(@Param("uid") Long uid, @Param("except") Long except, @Param("now") LocalDateTime now);

    long deleteByExpiresAtBefore(LocalDateTime t);
}
