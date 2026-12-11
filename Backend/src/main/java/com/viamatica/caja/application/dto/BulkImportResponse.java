package com.viamatica.caja.application.dto;

import java.util.List;

public record BulkImportResponse(int created, List<RowError> errors) {

	public record RowError(int row, String message) {
	}
}
