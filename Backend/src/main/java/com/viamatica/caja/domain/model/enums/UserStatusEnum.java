package com.viamatica.caja.domain.model.enums;

import com.viamatica.caja.domain.exception.DomainException;

public enum UserStatusEnum {
	ACT("Activo"),
	INA("Inactivo"),
	PEN("Pendiente de aprobación"),
	BLO("Bloqueado");

	private final String description;

	UserStatusEnum(String description) {
		this.description = description;
	}

	public String code() {
		return name();
	}

	public String description() {
		return description;
	}

	public static UserStatusEnum fromCode(String code) {
		try {
			return UserStatusEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new DomainException(ResponseCode.NEG_009, "Estado de usuario no reconocido: " + code);
		}
	}
}
