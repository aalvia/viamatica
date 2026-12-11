package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class CashRegister {

	private final Long id;
	private final String description;
	private final boolean active;

	private CashRegister(Long id, String description, boolean active) {
		if (description == null || description.isBlank() || description.length() > 80) {
			throw new DomainException(ResponseCode.VAL_001, "La caja requiere una descripción válida");
		}
		this.id = id;
		this.description = description;
		this.active = active;
	}

	public static CashRegister restore(Long id, String description, boolean active) {
		return new CashRegister(id, description, active);
	}

	public CashRegister deactivate() {
		return new CashRegister(id, description, false);
	}

	public Long id() {
		return id;
	}

	public String description() {
		return description;
	}

	public boolean active() {
		return active;
	}
}
