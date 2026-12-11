package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class ServiceDevice {

	private final Long id;
	private final String name;
	private final long serviceId;
	private final boolean active;

	private ServiceDevice(Long id, String name, long serviceId, boolean active) {
		if (name == null || name.isBlank()) {
			throw new DomainException(ResponseCode.VAL_001, "El equipo requiere nombre");
		}
		this.id = id;
		this.name = name;
		this.serviceId = serviceId;
		this.active = active;
	}

	public static ServiceDevice restore(Long id, String name, long serviceId, boolean active) {
		return new ServiceDevice(id, name, serviceId, active);
	}

	public ServiceDevice deactivate() {
		return new ServiceDevice(id, name, serviceId, false);
	}

	public Long id() {
		return id;
	}

	public String name() {
		return name;
	}

	public long serviceId() {
		return serviceId;
	}

	public boolean active() {
		return active;
	}
}
