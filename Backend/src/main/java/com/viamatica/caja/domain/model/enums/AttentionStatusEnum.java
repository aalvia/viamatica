package com.viamatica.caja.domain.model.enums;

import com.viamatica.caja.domain.exception.DomainException;

public enum AttentionStatusEnum {
	SOL("Solicitado"),
	CUR("En curso"),
	FIN("Finalizado");

	private final String description;

	AttentionStatusEnum(String description) {
		this.description = description;
	}

	public String code() {
		return name();
	}

	public String description() {
		return description;
	}

	public boolean canMoveTo(AttentionStatusEnum target) {
		return (this == SOL && target == CUR) || (this == CUR && target == FIN);
	}

	public static AttentionStatusEnum fromCode(String code) {
		try {
			return AttentionStatusEnum.valueOf(code);
		} catch (IllegalArgumentException | NullPointerException exception) {
			throw new DomainException(ResponseCode.NEG_009, "Estado de atención no reconocido: " + code);
		}
	}
}
