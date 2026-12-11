package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class PaymentMethod {

	private final Long id;
	private final String description;
	private final boolean active;

	private PaymentMethod(Long id, String description, boolean active) {
		if (description == null || description.isBlank()) {
			throw new DomainException(ResponseCode.VAL_001, "La forma de pago requiere descripción");
		}
		this.id = id;
		this.description = description;
		this.active = active;
	}

	public static PaymentMethod restore(Long id, String description, boolean active) {
		return new PaymentMethod(id, description, active);
	}

	public PaymentMethod deactivate() {
		return new PaymentMethod(id, description, false);
	}

	public Long id() {
		return id;
	}

	public Long getId() {
		return id;
	}

	public String description() {
		return description;
	}

	public String getDescription() {
		return description;
	}

	public boolean active() {
		return active;
	}

	public boolean isActive() {
		return active;
	}
}
