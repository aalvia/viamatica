package com.viamatica.caja.presentation.dashboard;

import java.time.Instant;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.viamatica.caja.application.dto.DashboardResponse;
import com.viamatica.caja.application.dto.HomeSummaryResponse;
import com.viamatica.caja.application.service.DashboardService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

	private final DashboardService dashboard;

	public DashboardController(DashboardService dashboard) {
		this.dashboard = dashboard;
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<DashboardResponse> indicators(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
		return ApiResponse.of(ResponseCode.SUC_000, dashboard.indicators(from, to));
	}

	@GetMapping("/summary")
	@PreAuthorize("isAuthenticated()")
	ApiResponse<HomeSummaryResponse> summary() {
		return ApiResponse.of(ResponseCode.SUC_000, dashboard.summary());
	}
}
