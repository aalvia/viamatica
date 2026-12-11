package com.viamatica.caja.application.dto;

import java.time.Instant;

public record CashAssignmentResponse(long userId, long cashId, boolean active, boolean sessionActive,
		Instant sessionStartedAt) {
}
