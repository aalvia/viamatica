package com.viamatica.caja.domain.model.enums;

import com.viamatica.caja.domain.exception.DomainException;

public enum ContractStatusEnum {
	VIG("Contrato vigente"),
	SUS("Contrato sustituido"),
	CAN("Contrato cancelado"),
	REN("Renovación de servicio");

	private final String description;

	ContractStatusEnum(String description) {
		this.description = description;
	}

	public String code() {
		return name();
	}

	public String description() {
		return description;
	}

	public boolean isOperable() {
		return this == VIG || this == REN;
	}

	public static ContractStatusEnum fromCode(String code) {
		try {
			return ContractStatusEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new DomainException(ResponseCode.NEG_009, "Estado de contrato no reconocido: " + code);
		}
	}
}
