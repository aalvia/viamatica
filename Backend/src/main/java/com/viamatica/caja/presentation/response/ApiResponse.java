package com.viamatica.caja.presentation.response;

import java.time.Instant;

import org.slf4j.MDC;

import com.viamatica.caja.domain.model.enums.ResponseCode;

public record ApiResponse<T>(String code, String message, Instant timestamp, String traceId, T data) {

	public static <T> ApiResponse<T> of(ResponseCode responseCode, T data) {
		return new ApiResponse<>(responseCode.code(), responseCode.message(), Instant.now(), currentTraceId(), data);
	}

	public static <T> ApiResponse<T> of(ResponseCode responseCode, String message, T data) {
		return new ApiResponse<>(responseCode.code(), message, Instant.now(), currentTraceId(), data);
	}

	private static String currentTraceId() {
		String traceId = MDC.get("traceId");
		return traceId == null ? "" : traceId;
	}
}
