package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.TurnCode;

public final class Turn {

	private final Long id;
	private final TurnCode code;
	private final Instant occurredAt;
	private final Long cashId;
	private final Long gestorId;
	private final long attentionTypeId;

	private Turn(Long id, TurnCode code, Instant occurredAt, Long cashId, Long gestorId, long attentionTypeId) {
		this.id = id;
		this.code = code;
		this.occurredAt = occurredAt;
		this.cashId = cashId;
		this.gestorId = gestorId;
		this.attentionTypeId = attentionTypeId;
	}

	public static Turn restore(Long id, TurnCode code, Instant occurredAt, Long cashId, Long gestorId,
			long attentionTypeId) {
		return new Turn(id, code, occurredAt, cashId, gestorId, attentionTypeId);
	}

	public Turn assign(long cashId, long gestorId) {
		return new Turn(id, code, occurredAt, cashId, gestorId, attentionTypeId);
	}

	public void assertMatches(AttentionType type) {
		if (type.id() == null || type.id() != attentionTypeId || !code.prefix().equals(type.prefix())) {
			throw new DomainException(ResponseCode.NEG_011);
		}
	}

	public Long id() {
		return id;
	}

	public TurnCode code() {
		return code;
	}

	public Instant occurredAt() {
		return occurredAt;
	}

	public Long cashId() {
		return cashId;
	}

	public Long gestorId() {
		return gestorId;
	}

	public long attentionTypeId() {
		return attentionTypeId;
	}
}
