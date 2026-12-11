package com.viamatica.caja.presentation.cash;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.viamatica.caja.application.dto.CashAssignmentResponse;
import com.viamatica.caja.application.dto.CashRequest;
import com.viamatica.caja.application.dto.CashResponse;
import com.viamatica.caja.application.service.CashService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/cashes")
public class CashController {

	private final CashService cashes;

	public CashController(CashService cashes) {
		this.cashes = cashes;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR','CAJERO')")
	ApiResponse<List<CashResponse>> findAll() {
		return ApiResponse.of(ResponseCode.SUC_000, cashes.findAll());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<CashResponse> create(@Valid @RequestBody CashRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, cashes.create(request));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<Void> deactivate(@PathVariable long id) {
		cashes.deactivate(id);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@GetMapping("/mine")
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<List<CashAssignmentResponse>> mine() {
		return ApiResponse.of(ResponseCode.SUC_000, cashes.mine());
	}

	@GetMapping("/{cashId}/cashiers")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR')")
	ApiResponse<List<CashAssignmentResponse>> assignments(@PathVariable long cashId) {
		return ApiResponse.of(ResponseCode.SUC_000, cashes.assignments(cashId));
	}

	@PostMapping("/{cashId}/cashiers/{userId}")
	@PreAuthorize("hasRole('GESTOR')")
	ApiResponse<CashAssignmentResponse> assign(@PathVariable long cashId, @PathVariable long userId) {
		return ApiResponse.of(ResponseCode.SUC_001, cashes.assign(cashId, userId));
	}

	@DeleteMapping("/{cashId}/cashiers/{userId}")
	@PreAuthorize("hasRole('GESTOR')")
	ApiResponse<Void> unassign(@PathVariable long cashId, @PathVariable long userId) {
		cashes.unassign(cashId, userId);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@PostMapping("/{cashId}/session")
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<CashAssignmentResponse> openSession(@PathVariable long cashId) {
		return ApiResponse.of(ResponseCode.SUC_002, cashes.openSession(cashId));
	}

	@DeleteMapping("/{cashId}/session")
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<CashAssignmentResponse> closeSession(@PathVariable long cashId) {
		return ApiResponse.of(ResponseCode.SUC_002, cashes.closeSession(cashId));
	}
}
