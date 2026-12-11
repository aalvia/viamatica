package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.model.vo.Money;

public final class Payment {

	private final Long id;
	private final Instant paidAt;
	private final Money amount;
	private final long clientId;
	private final long contractId;

	private Payment(Long id, Instant paidAt, Money amount, long clientId, long contractId) {
		this.id = id;
		this.paidAt = paidAt;
		this.amount = amount.positive();
		this.clientId = clientId;
		this.contractId = contractId;
	}

	public static Payment restore(Long id, Instant paidAt, Money amount, long clientId, long contractId) {
		return new Payment(id, paidAt, amount, clientId, contractId);
	}

	public Long id() {
		return id;
	}

	public Instant paidAt() {
		return paidAt;
	}

	public Money amount() {
		return amount;
	}

	public long clientId() {
		return clientId;
	}

	public long contractId() {
		return contractId;
	}
}
