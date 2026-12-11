package com.viamatica.caja.domain.model.enums;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public enum RoleEnum {
	ADMINISTRADOR,
	GESTOR,
	CAJERO,
	CLIENTE;

	public static RoleEnum fromName(String name) {
		try {
			return RoleEnum.valueOf(name);
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new DomainException(ResponseCode.NEG_009, "Rol no reconocido: " + name);
		}
	}
}
