package com.viamatica.caja.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.DeviceRequest;
import com.viamatica.caja.application.dto.DeviceResponse;
import com.viamatica.caja.application.dto.PaymentMethodResponse;
import com.viamatica.caja.application.dto.ServiceRequest;
import com.viamatica.caja.application.dto.ServiceResponse;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.InternetService;
import com.viamatica.caja.domain.model.PaymentMethod;
import com.viamatica.caja.domain.model.ServiceDevice;
import com.viamatica.caja.domain.model.vo.Money;
import com.viamatica.caja.domain.repository.PaymentMethodRepository;
import com.viamatica.caja.domain.repository.ServiceRepository;

@Service
public class CatalogService {

	private final ServiceRepository services;
	private final PaymentMethodRepository paymentMethods;

	public CatalogService(ServiceRepository services, PaymentMethodRepository paymentMethods) {
		this.services = services;
		this.paymentMethods = paymentMethods;
	}

	@Transactional(readOnly = true)
	public List<ServiceResponse> findServices() {
		return services.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional
	public ServiceResponse createService(ServiceRequest request) {
		InternetService saved = services.save(InternetService.restore(null, request.name(), request.description(),
				request.speedMbps(), new Money(request.price()), true));
		return toResponse(saved);
	}

	@Transactional
	public ServiceResponse updateService(long id, ServiceRequest request) {
		services.findById(id).orElseThrow(() -> new EntityNotFoundException("Servicio", id));
		return toResponse(services.save(InternetService.restore(id, request.name(), request.description(),
				request.speedMbps(), new Money(request.price()), true)));
	}

	@Transactional
	public void deactivateService(long id) {
		services.deactivate(id);
	}

	@Transactional(readOnly = true)
	public List<DeviceResponse> findDevices(long serviceId) {
		return services.findDevices(serviceId).stream().map(this::toResponse).toList();
	}

	@Transactional
	public DeviceResponse createDevice(long serviceId, DeviceRequest request) {
		services.findById(serviceId).orElseThrow(() -> new EntityNotFoundException("Servicio", serviceId));
		return toResponse(services.saveDevice(ServiceDevice.restore(null, request.name(), serviceId, true)));
	}

	@Transactional
	public void deactivateDevice(long id) {
		services.deactivateDevice(id);
	}

	@Transactional(readOnly = true)
	public List<PaymentMethodResponse> findPaymentMethods() {
		return paymentMethods.findAll().stream().map(this::toResponse).toList();
	}

	private ServiceResponse toResponse(InternetService service) {
		return new ServiceResponse(service.id(), service.name(), service.description(), service.speedMbps(),
				service.price().amount(), service.active());
	}

	private DeviceResponse toResponse(ServiceDevice device) {
		return new DeviceResponse(device.id(), device.name(), device.serviceId(), device.active());
	}

	private PaymentMethodResponse toResponse(PaymentMethod method) {
		return new PaymentMethodResponse(method.id(), method.description(), method.active());
	}
}
