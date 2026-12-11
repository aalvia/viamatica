package com.viamatica.caja.application.dto;

import jakarta.validation.constraints.NotNull;

public record GenerateTurnRequest(@NotNull Long attentionTypeId) {
}
