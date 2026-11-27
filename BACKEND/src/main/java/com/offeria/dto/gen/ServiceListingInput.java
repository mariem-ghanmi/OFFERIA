// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ServiceListingInput(
        @NotNull Long categoryId,
        Long subCategoryId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 20000) String description,
        @NotNull ServiceListingPriceType priceType,
        @DecimalMin("0") BigDecimal price,
        Long governorateId,
        Long cityId,
        @Size(max = 300) String serviceZone,
        @Min(1) Integer estimatedDurationMin
) {}
