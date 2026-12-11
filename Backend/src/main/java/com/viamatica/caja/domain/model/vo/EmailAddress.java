package com.viamatica.caja.domain.model.vo;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record EmailAddress(String value) {

	private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	public EmailAddress {
		if (value == null || value.length() > 120 || !FORMAT.matcher(value).matches()) {
			throw new DomainException(ResponseCode.VAL_009);
		}
	}
}
