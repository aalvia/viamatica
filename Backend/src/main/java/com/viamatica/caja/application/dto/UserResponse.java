package com.viamatica.caja.application.dto;

public record UserResponse(Long id, String username, String email, String role, String status) {
}
