package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record HashedPassword(String value) {

	private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

	public HashedPassword {
		if (value == null || !BCRYPT.matcher(value).matches()) {
			throw new DomainException(ResponseCode.VAL_003, "La contraseña almacenada debe ser un hash BCrypt");
		}
	}
}
