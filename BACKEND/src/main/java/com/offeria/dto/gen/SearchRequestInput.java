// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SearchRequestInput(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 20000) String description,
        @NotNull Long categoryId,
        Long subCategoryId,
        @DecimalMin("0") BigDecimal budgetMin,
        @DecimalMin("0") BigDecimal budgetMax,
        Long governorateId,
        Long cityId,
        @NotNull SearchRequestNeedType needType,
        Boolean urgent,
        LocalDateTime expiresAt
) {}
