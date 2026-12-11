package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;
import com.viamatica.caja.domain.model.enums.RoleEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequest(
		@NotBlank(message = "El nombre de usuario no cumple el formato")
		@Pattern(regexp = ValidationPatterns.USERNAME, message = "El nombre de usuario no cumple el formato")
		String username,
		@NotBlank(message = "La contraseña no cumple el formato")
		@Pattern(regexp = ValidationPatterns.PASSWORD, message = "La contraseña no cumple el formato")
		String password,
		@NotBlank(message = "El correo no cumple el formato")
		@Email(message = "El correo no cumple el formato")
		@Size(max = 120, message = "El correo no cumple el formato")
		String email,
		@NotNull(message = "Datos de entrada inválidos")
		RoleEnum role) {
}
