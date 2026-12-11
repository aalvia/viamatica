package com.viamatica.caja.domain.model.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public record Money(BigDecimal amount) {

	public Money {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
			throw new DomainException(ResponseCode.VAL_001, "El monto no puede ser negativo");
		}
		amount = amount.setScale(2, RoundingMode.HALF_UP);
	}

	public Money positive() {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new DomainException(ResponseCode.VAL_001, "El monto debe ser mayor a cero");
		}
		return this;
	}
}
