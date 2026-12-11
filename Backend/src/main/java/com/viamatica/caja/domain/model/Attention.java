package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class Attention {

	private final Long id;
	private final long turnId;
	private final long clientId;
	private final long attentionTypeId;
	private final AttentionStatusEnum status;

	private Attention(Long id, long turnId, long clientId, long attentionTypeId, AttentionStatusEnum status) {
		this.id = id;
		this.turnId = turnId;
		this.clientId = clientId;
		this.attentionTypeId = attentionTypeId;
		this.status = status;
	}

	public static Attention restore(Long id, long turnId, long clientId, long attentionTypeId,
			AttentionStatusEnum status) {
		return new Attention(id, turnId, clientId, attentionTypeId, status);
	}

	public static Attention start(long turnId, long clientId, long attentionTypeId) {
		return new Attention(null, turnId, clientId, attentionTypeId, AttentionStatusEnum.CUR);
	}

	public Attention advance(AttentionStatusEnum newStatus) {
		if (!status.canMoveTo(newStatus)) {
			throw new DomainException(ResponseCode.NEG_019);
		}
		return new Attention(id, turnId, clientId, attentionTypeId, newStatus);
	}

	public Long id() {
		return id;
	}

	public long turnId() {
		return turnId;
	}

	public long clientId() {
		return clientId;
	}

	public long attentionTypeId() {
		return attentionTypeId;
	}

	public AttentionStatusEnum status() {
		return status;
	}
}
