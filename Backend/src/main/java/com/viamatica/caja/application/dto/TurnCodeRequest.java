package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record TurnCodeRequest(
		@NotBlank(message = "El código de turno no cumple el formato")
		@Pattern(regexp = ValidationPatterns.TURN_DESCRIPTION, message = "El código de turno no cumple el formato")
		String description) {
}
