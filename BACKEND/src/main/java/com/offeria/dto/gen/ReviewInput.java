// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ReviewInput(
        @NotNull Long reviewerId,
        @NotNull Long profileId,
        Long serviceId,
        Long productId,
        @NotNull ReviewOperationType operationType,
        @NotNull Long operationId,
        @NotNull Integer rating,
        @Size(max = 20000) String commentText,
        ReviewStatus status,
        @Size(max = 20000) String proReply,
        LocalDateTime proRepliedAt,
        Boolean verified
) {}
