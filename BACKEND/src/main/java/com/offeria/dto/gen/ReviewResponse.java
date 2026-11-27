// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ReviewResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long reviewerId,
        Long profileId,
        Long serviceId,
        Long productId,
        ReviewOperationType operationType,
        Long operationId,
        Integer rating,
        String commentText,
        ReviewStatus status,
        String proReply,
        LocalDateTime proRepliedAt,
        Boolean verified
) {}
