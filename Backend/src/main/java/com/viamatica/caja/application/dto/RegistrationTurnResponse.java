package com.viamatica.caja.application.dto;

public record RegistrationTurnResponse(Long userId, String status, TurnResponse turn) {
}
