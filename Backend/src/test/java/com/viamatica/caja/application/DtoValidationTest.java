package com.viamatica.caja.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.viamatica.caja.application.dto.ClientRequest;
import com.viamatica.caja.application.dto.LoginRequest;
import com.viamatica.caja.application.dto.TurnCodeRequest;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class DtoValidationTest {

	private static Validator validator;

	@BeforeAll
	static void setUp() {
		validator = Validation.buildDefaultValidatorFactory().getValidator();
	}

	@Test
	void acceptsCredentialsThatMatchTheRequiredPatterns() {
		assertTrue(validator.validate(new LoginRequest("admin123", "Admin1234")).isEmpty());
	}

	@Test
	void rejectsUsernameWithoutANumberAndPasswordWithoutUppercase() {
		assertFalse(validator.validate(new LoginRequest("adminuser", "Admin1234")).isEmpty());
		assertFalse(validator.validate(new LoginRequest("admin123", "admin1234")).isEmpty());
	}

	@Test
	void enforcesClientIdentificationPhoneAndAddressLimits() {
		ClientRequest valid = client("0912345678", "0991234567",
				"Av. Francisco de Orellana 123 y Calle 10", "Edificio azul frente al parque lineal");
		assertTrue(validator.validate(valid).isEmpty());
		assertFalse(validator.validate(client("091234567", "0991234567",
				"Av. Francisco de Orellana 123 y Calle 10", "Edificio azul frente al parque lineal")).isEmpty());
		assertFalse(validator.validate(client("0912345678", "0812345678",
				"Av. Francisco de Orellana 123 y Calle 10", "Edificio azul frente al parque lineal")).isEmpty());
		assertFalse(validator.validate(client("0912345678", "0991234567", "Calle corta",
				"Edificio azul frente al parque lineal")).isEmpty());
	}

	@Test
	void enforcesTurnDescriptionPattern() {
		assertTrue(validator.validate(new TurnCodeRequest("PS0001")).isEmpty());
		assertFalse(validator.validate(new TurnCodeRequest("ps0001")).isEmpty());
		assertFalse(validator.validate(new TurnCodeRequest("PS001")).isEmpty());
	}

	private static ClientRequest client(String identification, String phone, String address, String reference) {
		return new ClientRequest("Maria", "Paredes", identification, "maria.paredes@correo.test", phone, address,
				reference);
	}
}
