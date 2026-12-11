package com.viamatica.caja.application.dto;

public record PasswordRecoveryResponse(String resetToken, long expiresInMinutes) {
}
