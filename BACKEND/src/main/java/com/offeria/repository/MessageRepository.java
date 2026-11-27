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

public interface MessageRepository extends JpaRepository<Message, Long>, JpaSpecificationExecutor<Message> {
    Page<Message> findByConversationIdAndHiddenFalse(Long conversationId, Pageable p);

    long countByConversationIdAndSenderIdNotAndReadAtIsNullAndHiddenFalse(Long conversationId, Long senderId);

    long countBySenderIdAndCreatedAtAfter(Long senderId, LocalDateTime t);

    Optional<Message> findFirstByConversationIdAndHiddenFalseOrderByCreatedAtDesc(Long conversationId);

    @Modifying
    @Query("update Message m set m.readAt = :now where m.conversationId = :c and m.senderId <> :u and m.readAt is null")
    int markRead(@Param("c") Long c, @Param("u") Long u, @Param("now") LocalDateTime now);

    List<Message> findBySenderId(Long senderId);
}
