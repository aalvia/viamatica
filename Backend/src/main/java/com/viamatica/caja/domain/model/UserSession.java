package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class UserSession {

	private final Long id;
	private final long userId;
	private final Instant loginAt;
	private final Instant logoutAt;
	private final boolean active;

	private UserSession(Long id, long userId, Instant loginAt, Instant logoutAt, boolean active) {
		if (loginAt == null || active == (logoutAt != null) || (logoutAt != null && logoutAt.isBefore(loginAt))) {
			throw new DomainException(ResponseCode.VAL_001, "La sesión de usuario tiene fechas inconsistentes");
		}
		this.id = id;
		this.userId = userId;
		this.loginAt = loginAt;
		this.logoutAt = logoutAt;
		this.active = active;
	}

	public static UserSession open(long userId, Instant loginAt) {
		return new UserSession(null, userId, loginAt, null, true);
	}

	public static UserSession restore(Long id, long userId, Instant loginAt, Instant logoutAt, boolean active) {
		return new UserSession(id, userId, loginAt, logoutAt, active);
	}

	public UserSession close(Instant when) {
		if (!active) {
			throw new DomainException(ResponseCode.NEG_013, "La sesión ya está cerrada");
		}
		return new UserSession(id, userId, loginAt, when, false);
	}

	public Long id() {
		return id;
	}

	public long userId() {
		return userId;
	}

	public Instant loginAt() {
		return loginAt;
	}

	public Instant logoutAt() {
		return logoutAt;
	}

	public boolean active() {
		return active;
	}
}
