package com.viamatica.caja.presentation.payment;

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

import com.viamatica.caja.application.dto.PaymentRequest;
import com.viamatica.caja.application.dto.PaymentResponse;
import com.viamatica.caja.application.service.PaymentService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/payments")
@PreAuthorize("hasRole('CAJERO')")
public class PaymentController {

	private final PaymentService payments;

	public PaymentController(PaymentService payments) {
		this.payments = payments;
	}

	@GetMapping("/client/{clientId}")
	ApiResponse<List<PaymentResponse>> findByClient(@PathVariable long clientId) {
		return ApiResponse.of(ResponseCode.SUC_000, payments.findByClient(clientId));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<PaymentResponse> register(@Valid @RequestBody PaymentRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, payments.register(request));
	}
}
