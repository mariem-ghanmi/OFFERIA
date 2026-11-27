// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record RewardInput(
        @NotBlank @Size(max = 150) String title,
        @Size(max = 20000) String description,
        @NotNull @Min(1) Integer costPoints,
        @NotNull @Min(0) Integer stock,
        @Size(max = 20000) String conditions,
        @Size(max = 30) String minLevel,
        Boolean active
) {}
