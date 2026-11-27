// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalAvailabilityResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long profileId,
        Integer dayOfWeek,
        String startTime,
        String endTime,
        Boolean active
) {}
