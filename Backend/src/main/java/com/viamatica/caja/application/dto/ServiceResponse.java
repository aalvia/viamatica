package com.viamatica.caja.application.dto;

import java.math.BigDecimal;

public record ServiceResponse(Long id, String name, String description, int speedMbps, BigDecimal price,
		boolean active) {
}
