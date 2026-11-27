// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record CityResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long governorateId,
        String name
) {}
