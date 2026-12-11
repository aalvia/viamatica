package com.viamatica.caja.application.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;

public record ContractRequest(
		@NotNull Long clientId,
		@NotNull Long serviceId,
		@NotNull Long paymentMethodId,
		@NotNull Instant startAt,
		Instant endAt) {
}
