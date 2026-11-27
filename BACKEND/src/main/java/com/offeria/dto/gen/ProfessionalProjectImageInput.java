// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProfessionalProjectImageInput(
        @NotNull Long projectId,
        @NotNull Long fileId,
        @Size(max = 200) String caption,
        Integer sortOrder
) {}
