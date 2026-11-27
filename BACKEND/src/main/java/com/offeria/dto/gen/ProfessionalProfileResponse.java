// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProfileResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long userId,
        String slug,
        String displayName,
        String headline,
        String description,
        Long categoryId,
        Integer experienceYears,
        Long governorateId,
        Long cityId,
        String serviceZone,
        String contactPhone,
        String contactEmail,
        Boolean showContact,
        Boolean active,
        Boolean verified,
        BigDecimal ratingAvg,
        Integer ratingCount,
        Integer viewCount
) {}
