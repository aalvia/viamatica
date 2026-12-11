package com.viamatica.caja.infrastructure.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.viamatica.caja.domain.security.PasswordHasher;

@Component
public class BcryptPasswordHasher implements PasswordHasher {

	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	@Override
	public String hash(String plainPassword) {
		return encoder.encode(plainPassword);
	}

	@Override
	public boolean matches(String plainPassword, String hashedPassword) {
		return encoder.matches(plainPassword, hashedPassword);
	}
}
