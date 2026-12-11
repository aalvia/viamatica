package com.viamatica.caja.application.dto;

public record ClientResponse(Long id, String name, String lastName, String identification, String email,
		String phoneNumber, String address, String referenceAddress, String status, Long userId) {
}
