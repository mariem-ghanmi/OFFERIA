// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ExchangeOfferResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long ownerId,
        Long offeredProductId,
        String title,
        String wantedDescription,
        Long wantedCategoryId,
        Long governorateId,
        Long cityId,
        ExchangeOfferStatus status
) {}
