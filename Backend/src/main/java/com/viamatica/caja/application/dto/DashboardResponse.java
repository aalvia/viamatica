package com.viamatica.caja.application.dto;

import java.util.List;

public record DashboardResponse(long activeSessions, long inactiveSessions, long blockedUsers, long pendingUsers,
		long inactiveUsers, long cashes, long cashiers, long gestores, long turnsInRange, long attendedInRange,
		List<CashIndicator> cashDetail, List<CashierIndicator> cashierDetail, List<GestorIndicator> gestorDetail) {

	public record CashIndicator(Long id, String description, long cashiers, String operatedBy, long turns,
			long attended) {
	}

	public record CashierIndicator(String username, String status, String cashes, boolean operating, long logins) {
	}

	public record GestorIndicator(String username, String status, long turnsAssigned, long usersCreated,
			long logins) {
	}
}
