package com.viamatica.caja.presentation.catalog;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.viamatica.caja.application.dto.DeviceRequest;
import com.viamatica.caja.application.dto.DeviceResponse;
import com.viamatica.caja.application.dto.PaymentMethodResponse;
import com.viamatica.caja.application.dto.ServiceRequest;
import com.viamatica.caja.application.dto.ServiceResponse;
import com.viamatica.caja.application.service.CatalogService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
public class CatalogController {

	private final CatalogService catalog;

	public CatalogController(CatalogService catalog) {
		this.catalog = catalog;
	}

	@GetMapping("/services")
	@PreAuthorize("isAuthenticated()")
	ApiResponse<List<ServiceResponse>> findServices() {
		return ApiResponse.of(ResponseCode.SUC_000, catalog.findServices());
	}

	@PostMapping("/services")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<ServiceResponse> createService(@Valid @RequestBody ServiceRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, catalog.createService(request));
	}

	@PutMapping("/services/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<ServiceResponse> updateService(@PathVariable long id, @Valid @RequestBody ServiceRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, catalog.updateService(id, request));
	}

	@DeleteMapping("/services/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<Void> deactivateService(@PathVariable long id) {
		catalog.deactivateService(id);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@GetMapping("/services/{id}/devices")
	@PreAuthorize("isAuthenticated()")
	ApiResponse<List<DeviceResponse>> findDevices(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_000, catalog.findDevices(id));
	}

	@PostMapping("/services/{id}/devices")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<DeviceResponse> createDevice(@PathVariable long id, @Valid @RequestBody DeviceRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, catalog.createDevice(id, request));
	}

	@DeleteMapping("/devices/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<Void> deactivateDevice(@PathVariable long id) {
		catalog.deactivateDevice(id);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@GetMapping("/payment-methods")
	@PreAuthorize("isAuthenticated()")
	ApiResponse<List<PaymentMethodResponse>> paymentMethods() {
		return ApiResponse.of(ResponseCode.SUC_000, catalog.findPaymentMethods());
	}
}
