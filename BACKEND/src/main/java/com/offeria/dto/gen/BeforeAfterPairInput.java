// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record BeforeAfterPairInput(
        Long projectId,
        @NotNull Long beforeFileId,
        @NotNull Long afterFileId,
        @Size(max = 200) String title,
        @Size(max = 20000) String description,
        LocalDate doneOn,
        Long categoryId
) {}
