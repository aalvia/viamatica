package com.viamatica.caja.application.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(@NotNull Long clientId, @NotNull Long contractId, @NotNull @Positive BigDecimal amount) {
}
