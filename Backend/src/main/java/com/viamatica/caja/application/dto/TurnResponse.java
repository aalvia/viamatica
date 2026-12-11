package com.viamatica.caja.application.dto;

public record TurnResponse(Long id, String description, Long attentionTypeId, String status, Long attentionId,
		Long cashId, Long clientId) {
}
