// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record BeforeAfterPairResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long profileId,
        Long projectId,
        Long beforeFileId,
        Long afterFileId,
        String title,
        String description,
        LocalDate doneOn,
        Long categoryId
) {}
