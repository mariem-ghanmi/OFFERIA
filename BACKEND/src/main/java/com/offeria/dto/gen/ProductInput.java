// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProductInput(
        @NotNull Long categoryId,
        Long subCategoryId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 20000) String description,
        @NotNull @DecimalMin("0") BigDecimal price,
        @NotNull ProductItemCondition itemCondition,
        @Size(max = 300) String usageNote,
        @NotNull @Min(0) Integer quantity,
        Long governorateId,
        Long cityId,
        @NotNull ProductDeliveryMode deliveryMode
) {}
