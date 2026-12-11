package com.viamatica.caja.infrastructure.persistence;

import java.sql.SQLException;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class PersistenceExceptions {

	private PersistenceExceptions() {
	}

	public static DomainException translate(RuntimeException exception) {
		String message = rootMessage(exception);
		String state = sqlState(exception);
		if (message.contains("máximo de 2 cajeros")) {
			return new DomainException(ResponseCode.NEG_003, message);
		}
		if (message.contains("rol CAJERO")) {
			return new DomainException(ResponseCode.NEG_005, message);
		}
		if (message.contains("uq_usercash_sesion_activa")) {
			return new DomainException(ResponseCode.NEG_004);
		}
		if (message.contains("uq_user_session_activa")) {
			return new DomainException(ResponseCode.NEG_013);
		}
		if (message.contains("rol CLIENTE")) {
			return new DomainException(ResponseCode.NEG_012, message);
		}
		if (message.contains("contrato vigente") || message.contains("Estado actual")) {
			return new DomainException(ResponseCode.NEG_006, message);
		}
		if (message.contains("velocidad")) {
			return new DomainException(ResponseCode.NEG_007, message);
		}
		if (message.contains("no está activo")) {
			return new DomainException(ResponseCode.NEG_008, message);
		}
		if (message.contains("agotó el correlativo")) {
			return new DomainException(ResponseCode.NEG_016, message);
		}
		if (message.contains("tipo de atención")) {
			return new DomainException(ResponseCode.NEG_011, message);
		}
		if ("23505".equals(state) && message.contains("username")) {
			return new DomainException(ResponseCode.NEG_001);
		}
		if ("23505".equals(state) && message.contains("identification")) {
			return new DomainException(ResponseCode.NEG_002);
		}
		if (message.contains("no existe")) {
			return new DomainException(ResponseCode.NEG_009, message);
		}
		return new DomainException(ResponseCode.ERR_001, message);
	}

	private static String rootMessage(Throwable exception) {
		Throwable current = exception;
		String message = exception.getMessage() == null ? "" : exception.getMessage();
		while (current.getCause() != null) {
			current = current.getCause();
			if (current.getMessage() != null && !current.getMessage().isBlank()) {
				message = current.getMessage();
			}
		}
		return message;
	}

	private static String sqlState(Throwable exception) {
		Throwable current = exception;
		while (current != null) {
			if (current instanceof SQLException sqlException && sqlException.getSQLState() != null) {
				return sqlException.getSQLState();
			}
			current = current.getCause();
		}
		return "";
	}
}
