package com.viamatica.caja.domain.exception;

import com.viamatica.caja.domain.model.enums.ResponseCode;

public class EntityNotFoundException extends DomainException {

	public EntityNotFoundException(String entity, Object id) {
		super(ResponseCode.NEG_009, entity + " no encontrado: " + id);
	}
}
