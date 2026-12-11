package com.viamatica.caja.domain.exception;

import com.viamatica.caja.domain.model.enums.ResponseCode;

public class DomainException extends RuntimeException {

	private final ResponseCode responseCode;

	public DomainException(ResponseCode responseCode) {
		super(responseCode.message());
		this.responseCode = responseCode;
	}

	public DomainException(ResponseCode responseCode, String message) {
		super(message);
		this.responseCode = responseCode;
	}

	public ResponseCode responseCode() {
		return responseCode;
	}
}
