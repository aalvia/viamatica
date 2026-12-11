package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class MenuOption {

	private final Long id;
	private final String label;
	private final String route;
	private final String icon;
	private final int displayOrder;
	private final boolean active;

	private MenuOption(Long id, String label, String route, String icon, int displayOrder, boolean active) {
		if (label == null || label.isBlank() || route == null || route.isBlank() || displayOrder <= 0) {
			throw new DomainException(ResponseCode.VAL_001, "La opción de menú está incompleta");
		}
		this.id = id;
		this.label = label;
		this.route = route;
		this.icon = icon;
		this.displayOrder = displayOrder;
		this.active = active;
	}

	public static MenuOption restore(Long id, String label, String route, String icon, int displayOrder,
			boolean active) {
		return new MenuOption(id, label, route, icon, displayOrder, active);
	}

	public MenuOption deactivate() {
		return new MenuOption(id, label, route, icon, displayOrder, false);
	}

	public Long id() {
		return id;
	}

	public String label() {
		return label;
	}

	public String route() {
		return route;
	}

	public String icon() {
		return icon;
	}

	public int displayOrder() {
		return displayOrder;
	}

	public boolean active() {
		return active;
	}
}
