package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record PhoneNumber(String value) {

	private static final Pattern FORMAT = Pattern.compile("^09\\d{8,}$");

	public PhoneNumber {
		if (value == null || value.length() > 20 || !FORMAT.matcher(value).matches()) {
			throw new DomainException(ResponseCode.VAL_005);
		}
	}
}
