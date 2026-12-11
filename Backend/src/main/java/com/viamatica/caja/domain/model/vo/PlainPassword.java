package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record PlainPassword(String value) {

	private static final Pattern FORMAT = Pattern.compile("^(?=.*[A-Z])(?=.*\\d).{8,30}$");

	public PlainPassword {
		if (value == null || !FORMAT.matcher(value).matches()) {
			throw new DomainException(ResponseCode.VAL_003);
		}
	}
}
