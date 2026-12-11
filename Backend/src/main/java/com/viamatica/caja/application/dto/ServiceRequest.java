package com.viamatica.caja.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ServiceRequest(
		@NotBlank @Size(max = 80) String name,
		@NotBlank @Size(max = 200) String description,
		@Positive int speedMbps,
		@NotNull @DecimalMin("0.00") BigDecimal price) {
}
