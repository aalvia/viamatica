package com.viamatica.caja.application.dto;

import java.util.List;

public record HomeSummaryResponse(UserResponse user, long turnsToday, List<UserResponse> pendingUsers,
		List<TurnResponse> requested, List<TurnResponse> inProgress, List<TurnResponse> finished,
		boolean needsContractTurn) {
}
