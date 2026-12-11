package com.viamatica.caja.presentation.contract;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.viamatica.caja.application.dto.ChangePaymentRequest;
import com.viamatica.caja.application.dto.ChangeServiceRequest;
import com.viamatica.caja.application.dto.ContractRequest;
import com.viamatica.caja.application.dto.ContractResponse;
import com.viamatica.caja.application.service.ContractService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/contracts")
@PreAuthorize("hasRole('CAJERO')")
public class ContractController {

	private final ContractService contracts;

	public ContractController(ContractService contracts) {
		this.contracts = contracts;
	}

	@GetMapping("/client/{clientId}")
	ApiResponse<List<ContractResponse>> findByClient(@PathVariable long clientId) {
		return ApiResponse.of(ResponseCode.SUC_000, contracts.findByClient(clientId));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<ContractResponse> create(@Valid @RequestBody ContractRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, contracts.create(request));
	}

	@PostMapping("/{id}/service")
	ApiResponse<ContractResponse> changeService(@PathVariable long id, @Valid @RequestBody ChangeServiceRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, contracts.changeService(id, request));
	}

	@PostMapping("/{id}/payment-method")
	ApiResponse<ContractResponse> changePayment(@PathVariable long id, @Valid @RequestBody ChangePaymentRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, contracts.changePaymentMethod(id, request));
	}

	@PostMapping("/{id}/cancel")
	ApiResponse<ContractResponse> cancel(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_002, contracts.cancel(id));
	}
}
