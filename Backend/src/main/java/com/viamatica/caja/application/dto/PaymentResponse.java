package com.viamatica.caja.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(Long id, Instant paidAt, BigDecimal amount, long clientId, long contractId) {
}
