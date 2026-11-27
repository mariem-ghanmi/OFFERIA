// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProfileInput(
        @NotBlank @Size(max = 150) String displayName,
        @Size(max = 200) String headline,
        @Size(max = 20000) String description,
        Long categoryId,
        @Min(0) Integer experienceYears,
        Long governorateId,
        Long cityId,
        @Size(max = 300) String serviceZone,
        @Size(max = 30) String contactPhone,
        @Size(max = 190) String contactEmail,
        Boolean showContact,
        Boolean active
) {}
