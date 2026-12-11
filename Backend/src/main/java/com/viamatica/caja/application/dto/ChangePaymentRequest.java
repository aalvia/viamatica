package com.viamatica.caja.application.dto;

import jakarta.validation.constraints.NotNull;

public record ChangePaymentRequest(@NotNull Long paymentMethodId) {
}
