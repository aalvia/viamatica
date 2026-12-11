package com.viamatica.caja.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CashRequest(
		@NotBlank(message = "Datos de entrada inválidos")
		@Size(max = 80, message = "Datos de entrada inválidos")
		String description) {
}
