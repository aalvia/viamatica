package com.viamatica.caja.domain.security;

public interface PasswordHasher {

	String hash(String plainPassword);

	boolean matches(String plainPassword, String hashedPassword);
}
