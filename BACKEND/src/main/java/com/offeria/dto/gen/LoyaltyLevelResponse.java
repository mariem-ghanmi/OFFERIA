// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record LoyaltyLevelResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        String name,
        Integer minLifetimePoints,
        Integer sortOrder
) {}
