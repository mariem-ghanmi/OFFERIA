// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record LoyaltyLevelInput(
        @NotBlank @Size(max = 30) String name,
        @NotNull @Min(0) Integer minLifetimePoints,
        @NotNull Integer sortOrder
) {}
