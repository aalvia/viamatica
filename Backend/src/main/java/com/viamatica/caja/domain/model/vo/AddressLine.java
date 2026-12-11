package com.viamatica.caja.domain.model.vo;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record AddressLine(String value, ResponseCode errorCode) {

	public AddressLine {
		if (value == null || value.length() < 20 || value.length() > 100) {
			throw new DomainException(errorCode);
		}
	}

	public static AddressLine address(String value) {
		return new AddressLine(value, ResponseCode.VAL_006);
	}

	public static AddressLine reference(String value) {
		return new AddressLine(value, ResponseCode.VAL_007);
	}
}
