package com.viamatica.caja.application.dto;

public record DashboardResponse(long activeSessions, long inactiveSessions, long blockedUsers, long cashes,
		long cashiers, long gestores, long turnsInRange) {
}
