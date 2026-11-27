// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ProductResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long ownerId,
        Long categoryId,
        Long subCategoryId,
        String title,
        String description,
        BigDecimal price,
        ProductItemCondition itemCondition,
        String usageNote,
        Integer quantity,
        Long governorateId,
        Long cityId,
        ProductDeliveryMode deliveryMode,
        ProductStatus status,
        Integer viewCount,
        BigDecimal ratingAvg,
        Integer ratingCount
) {}
