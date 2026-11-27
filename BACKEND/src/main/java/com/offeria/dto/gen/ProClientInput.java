// GÉNÉRÉ par DOCUMENTATION/generateur/generate.py à partir de spec.py — ne pas modifier à la main.
package com.offeria.dto.gen;

import com.offeria.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record ProClientInput(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 30) String phone,
        @Size(max = 190) String email,
        @Size(max = 20000) String note
) {}
