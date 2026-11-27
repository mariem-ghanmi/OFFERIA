// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProjectResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long profileId,
        String title,
        String description,
        Long categoryId,
        LocalDate completedOn,
        BigDecimal priceIndicative,
        String location,
        String skillsUsed,
        Integer durationDays,
        String resultDescription,
        ProfessionalProjectStatus status,
        Integer viewCount
) {}
