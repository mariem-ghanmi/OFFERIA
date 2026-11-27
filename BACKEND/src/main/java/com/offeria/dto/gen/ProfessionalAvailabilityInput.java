// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalAvailabilityInput(
        @NotNull @Min(1) @Max(7) Integer dayOfWeek,
        @NotBlank @Size(max = 5) String startTime,
        @NotBlank @Size(max = 5) String endTime,
        Boolean active
) {}
