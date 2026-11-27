// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ServiceListingResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long ownerId,
        Long categoryId,
        Long subCategoryId,
        String title,
        String description,
        ServiceListingPriceType priceType,
        BigDecimal price,
        Long governorateId,
        Long cityId,
        String serviceZone,
        Integer estimatedDurationMin,
        ServiceListingStatus status,
        Integer viewCount,
        BigDecimal ratingAvg,
        Integer ratingCount
) {}
