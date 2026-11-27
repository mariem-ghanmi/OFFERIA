// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record SubCategoryInput(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 120) String slug,
        Boolean active
) {}
