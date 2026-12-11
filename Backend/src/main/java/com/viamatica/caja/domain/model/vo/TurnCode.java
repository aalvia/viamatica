package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record TurnCode(String value) {

	private static final Pattern FORMAT = Pattern.compile("^[A-Z]{2}\\d{4}$");

	public TurnCode {
		if (value == null || !FORMAT.matcher(value).matches()) {
			throw new DomainException(ResponseCode.VAL_008);
		}
	}

	public String prefix() {
		return value.substring(0, 2);
	}
}
