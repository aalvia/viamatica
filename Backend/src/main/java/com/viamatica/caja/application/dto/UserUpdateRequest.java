package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
		@Email(message = "El correo no cumple el formato")
		@Size(max = 120, message = "El correo no cumple el formato")
		String email,
		@Pattern(regexp = ValidationPatterns.PASSWORD, message = "La contraseña no cumple el formato")
		String password,
		UserStatusEnum status) {
}
