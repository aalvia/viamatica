package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class CashAssignment {

	private final long userId;
	private final long cashId;
	private final boolean active;
	private final boolean sessionActive;
	private final Instant sessionStartedAt;

	private CashAssignment(long userId, long cashId, boolean active, boolean sessionActive, Instant sessionStartedAt) {
		if (sessionActive == (sessionStartedAt == null)) {
			throw new DomainException(ResponseCode.VAL_001, "La sesión de caja requiere fecha solo cuando está activa");
		}
		this.userId = userId;
		this.cashId = cashId;
		this.active = active;
		this.sessionActive = sessionActive;
		this.sessionStartedAt = sessionStartedAt;
	}

	public static CashAssignment restore(long userId, long cashId, boolean active, boolean sessionActive,
			Instant sessionStartedAt) {
		return new CashAssignment(userId, cashId, active, sessionActive, sessionStartedAt);
	}

	public static CashAssignment assign(long userId, long cashId) {
		return new CashAssignment(userId, cashId, true, false, null);
	}

	public CashAssignment openSession(Instant when) {
		if (!active) {
			throw new DomainException(ResponseCode.NEG_005, "No se puede abrir sesión en una asignación inactiva");
		}
		if (sessionActive) {
			throw new DomainException(ResponseCode.NEG_004);
		}
		return new CashAssignment(userId, cashId, true, true, when);
	}

	public CashAssignment closeSession() {
		return new CashAssignment(userId, cashId, active, false, null);
	}

	public CashAssignment deactivate() {
		return new CashAssignment(userId, cashId, false, false, null);
	}

	public long userId() {
		return userId;
	}

	public long cashId() {
		return cashId;
	}

	public boolean active() {
		return active;
	}

	public boolean sessionActive() {
		return sessionActive;
	}

	public Instant sessionStartedAt() {
		return sessionStartedAt;
	}
}
