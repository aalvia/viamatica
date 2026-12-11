package com.viamatica.caja.application.validation;

public final class ValidationPatterns {

	public static final String USERNAME = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z0-9]{8,20}$";
	public static final String PASSWORD = "^(?=.*[A-Z])(?=.*\\d).{8,30}$";
	public static final String IDENTIFICATION = "^\\d{10,13}$";
	public static final String PHONE_NUMBER = "^09\\d{8,}$";
	public static final String TURN_DESCRIPTION = "^[A-Z]{2}\\d{4}$";

	private ValidationPatterns() {
	}
}
