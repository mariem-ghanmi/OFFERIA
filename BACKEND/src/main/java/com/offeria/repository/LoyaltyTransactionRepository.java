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

public interface LoyaltyTransactionRepository extends JpaRepository<LoyaltyTransaction, Long>, JpaSpecificationExecutor<LoyaltyTransaction> {
    boolean existsBySourceTypeAndSourceIdAndType(String sourceType, String sourceId, LoyaltyTransactionType type);

    Page<LoyaltyTransaction> findByAccountId(Long accountId, Pageable p);

    @Query("select coalesce(sum(t.points), 0) from LoyaltyTransaction t where t.accountId = :a and t.type = com.offeria.enums.LoyaltyTransactionType.EARN and t.createdAt >= :since")
    long sumEarnedSince(@Param("a") Long a, @Param("since") LocalDateTime since);
}
