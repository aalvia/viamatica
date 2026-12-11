package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.Money;

public final class InternetService {

	private final Long id;
	private final String name;
	private final String description;
	private final int speedMbps;
	private final Money price;
	private final boolean active;

	private InternetService(Long id, String name, String description, int speedMbps, Money price, boolean active) {
		if (name == null || name.isBlank() || description == null || description.isBlank() || speedMbps <= 0) {
			throw new DomainException(ResponseCode.VAL_001, "El servicio requiere nombre, descripción y velocidad");
		}
		this.id = id;
		this.name = name;
		this.description = description;
		this.speedMbps = speedMbps;
		this.price = price;
		this.active = active;
	}

	public static InternetService restore(Long id, String name, String description, int speedMbps, Money price,
			boolean active) {
		return new InternetService(id, name, description, speedMbps, price, active);
	}

	public InternetService deactivate() {
		return new InternetService(id, name, description, speedMbps, price, false);
	}

	public Long id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String description() {
		return description;
	}

	public int speedMbps() {
		return speedMbps;
	}

	public Money price() {
		return price;
	}

	public boolean active() {
		return active;
	}
}
