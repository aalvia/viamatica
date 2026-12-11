package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record Username(String value) {

	private static final Pattern FORMAT = Pattern.compile("^[A-Za-z0-9]{8,20}$");

	public Username {
		if (value == null || !FORMAT.matcher(value).matches() || !value.chars().anyMatch(Character::isLetter)
				|| !value.chars().anyMatch(Character::isDigit)) {
			throw new DomainException(ResponseCode.VAL_002);
		}
	}
}
