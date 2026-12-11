package com.viamatica.caja.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DeviceRequest(@NotBlank @Size(max = 80) String name) {
}
