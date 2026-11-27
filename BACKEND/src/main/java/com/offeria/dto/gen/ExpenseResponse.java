// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import java.math.BigDecimal;
import java.time.*;

public record ExpenseResponse(
        Long id,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long profileId,
        String label,
        String expenseCategory,
        BigDecimal amount,
        LocalDate spentOn,
        String note
) {}
