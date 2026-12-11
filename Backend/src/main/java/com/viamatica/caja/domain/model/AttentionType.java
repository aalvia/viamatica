package com.viamatica.caja.domain.model;

import java.util.regex.Pattern;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class AttentionType {

	private static final Pattern PREFIX = Pattern.compile("^[A-Z]{2}$");

	private final Long id;
	private final String prefix;
	private final String description;

	private AttentionType(Long id, String prefix, String description) {
		if (prefix == null || !PREFIX.matcher(prefix).matches() || description == null || description.isBlank()) {
			throw new DomainException(ResponseCode.VAL_001, "El tipo de atención requiere prefijo y descripción");
		}
		this.id = id;
		this.prefix = prefix;
		this.description = description;
	}

	public static AttentionType restore(Long id, String prefix, String description) {
		return new AttentionType(id, prefix.trim(), description);
	}

	public Long id() {
		return id;
	}

	public String prefix() {
		return prefix;
	}

	public String description() {
		return description;
	}
}
