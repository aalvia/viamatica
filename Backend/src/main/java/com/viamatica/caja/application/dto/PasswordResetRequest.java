package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PasswordResetRequest(
		@NotBlank(message = "Token ausente o inválido")
		String resetToken,
		@NotBlank(message = "La contraseña no cumple el formato")
		@Pattern(regexp = ValidationPatterns.PASSWORD, message = "La contraseña no cumple el formato")
		String password) {
}
