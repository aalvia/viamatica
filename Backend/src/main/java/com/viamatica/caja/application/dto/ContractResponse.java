package com.viamatica.caja.application.dto;

import java.time.Instant;

public record ContractResponse(Long id, Instant startAt, Instant endAt, long serviceId, String status, long clientId,
		long paymentMethodId) {
}
