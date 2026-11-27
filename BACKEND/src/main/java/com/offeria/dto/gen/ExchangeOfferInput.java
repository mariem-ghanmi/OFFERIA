// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ExchangeOfferInput(
        @NotNull Long offeredProductId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 20000) String wantedDescription,
        Long wantedCategoryId,
        Long governorateId,
        Long cityId
) {}
