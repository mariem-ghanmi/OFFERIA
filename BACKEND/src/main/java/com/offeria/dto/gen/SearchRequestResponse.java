// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record SearchRequestResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long ownerId,
        String title,
        String description,
        Long categoryId,
        Long subCategoryId,
        BigDecimal budgetMin,
        BigDecimal budgetMax,
        Long governorateId,
        Long cityId,
        SearchRequestNeedType needType,
        Boolean urgent,
        LocalDateTime expiresAt,
        SearchRequestStatus status,
        Integer viewCount
) {}
