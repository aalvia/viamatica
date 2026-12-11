package com.viamatica.caja.domain.model.enums;

import com.viamatica.caja.domain.exception.DomainException;

public enum ClientStatusEnum {
	ACT,
	INA;

	public String code() {
		return name();
	}

	public static ClientStatusEnum fromCode(String code) {
		try {
			return ClientStatusEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new DomainException(ResponseCode.NEG_009, "Estado de cliente no reconocido: " + code);
		}
	}
}
