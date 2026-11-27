package com.offeria.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusChange(@NotBlank String status) {}
