package com.viamatica.caja.application.dto;

public record LoginResponse(String token, String tokenType, long expiresInMinutes, String username, String role) {
}
