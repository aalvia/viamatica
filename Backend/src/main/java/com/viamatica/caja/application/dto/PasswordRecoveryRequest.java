package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PasswordRecoveryRequest(
		@NotBlank(message = "El nombre de usuario no cumple el formato")
		@Pattern(regexp = ValidationPatterns.USERNAME, message = "El nombre de usuario no cumple el formato")
		String username) {
}
