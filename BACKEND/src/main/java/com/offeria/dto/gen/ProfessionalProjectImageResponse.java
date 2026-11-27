// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProjectImageResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long projectId,
        Long fileId,
        String caption,
        Integer sortOrder
) {}
