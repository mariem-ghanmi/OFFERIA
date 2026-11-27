// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ExpenseInput(
        @NotBlank @Size(max = 200) String label,
        @Size(max = 80) String expenseCategory,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate spentOn,
        @Size(max = 20000) String note
) {}
