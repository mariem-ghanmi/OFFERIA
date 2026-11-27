// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProjectInput(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 20000) String description,
        Long categoryId,
        LocalDate completedOn,
        @DecimalMin("0") BigDecimal priceIndicative,
        @Size(max = 200) String location,
        @Size(max = 300) String skillsUsed,
        @Min(0) Integer durationDays,
        @Size(max = 20000) String resultDescription
) {}
