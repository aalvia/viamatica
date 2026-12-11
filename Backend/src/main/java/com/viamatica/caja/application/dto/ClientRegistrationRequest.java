package com.viamatica.caja.application.dto;

import com.viamatica.caja.application.validation.ValidationPatterns;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientRegistrationRequest(
		@NotBlank(message = "El nombre de usuario no cumple el formato")
		@Pattern(regexp = ValidationPatterns.USERNAME, message = "El nombre de usuario no cumple el formato")
		String username,
		@NotBlank(message = "La contraseña no cumple el formato")
		@Pattern(regexp = ValidationPatterns.PASSWORD, message = "La contraseña no cumple el formato")
		String password,
		@NotBlank(message = "Datos de entrada inválidos")
		@Size(max = 80, message = "Datos de entrada inválidos")
		String name,
		@NotBlank(message = "Datos de entrada inválidos")
		@Size(max = 80, message = "Datos de entrada inválidos")
		String lastName,
		@NotBlank(message = "La identificación no cumple el formato")
		@Pattern(regexp = ValidationPatterns.IDENTIFICATION, message = "La identificación no cumple el formato")
		String identification,
		@NotBlank(message = "El correo no cumple el formato")
		@Email(message = "El correo no cumple el formato")
		@Size(max = 120, message = "El correo no cumple el formato")
		String email,
		@NotBlank(message = "El teléfono no cumple el formato")
		@Pattern(regexp = ValidationPatterns.PHONE_NUMBER, message = "El teléfono no cumple el formato")
		String phoneNumber,
		@NotBlank(message = "La dirección no cumple el formato")
		@Size(min = 20, max = 100, message = "La dirección no cumple el formato")
		String address,
		@NotBlank(message = "La referencia de la dirección no cumple el formato")
		@Size(min = 20, max = 100, message = "La referencia de la dirección no cumple el formato")
		String referenceAddress) {
}
