package com.viamatica.caja.application.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.ChangePaymentRequest;
import com.viamatica.caja.application.dto.ChangeServiceRequest;
import com.viamatica.caja.application.dto.ContractRequest;
import com.viamatica.caja.application.dto.ContractResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.InternetService;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.enums.ContractStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.repository.ContractRepository;
import com.viamatica.caja.domain.repository.PaymentMethodRepository;
import com.viamatica.caja.domain.repository.ServiceRepository;

@Service
public class ContractService {

	private final ContractRepository contracts;
	private final ServiceRepository services;
	private final PaymentMethodRepository paymentMethods;
	private final OperationGuard guard;

	public ContractService(ContractRepository contracts, ServiceRepository services,
			PaymentMethodRepository paymentMethods, OperationGuard guard) {
		this.contracts = contracts;
		this.services = services;
		this.paymentMethods = paymentMethods;
		this.guard = guard;
	}

	@Transactional(readOnly = true)
	public List<ContractResponse> findByClient(long clientId) {
		guard.requireClientReady(clientId);
		return contracts.findActiveByClient(clientId).stream().map(this::toResponse).toList();
	}

	@Transactional
	public ContractResponse create(ContractRequest request) {
		guard.requireCashierSession();
		guard.requireClientReady(request.clientId());
		InternetService service = services.findById(request.serviceId())
				.orElseThrow(() -> new EntityNotFoundException("Servicio", request.serviceId()));
		if (!service.active()) {
			throw new DomainException(ResponseCode.NEG_008);
		}
		paymentMethods.findById(request.paymentMethodId())
				.orElseThrow(() -> new EntityNotFoundException("Forma de pago", request.paymentMethodId()));
		ServiceContract saved = contracts.save(ServiceContract.restore(null, request.startAt(), request.endAt(),
				request.serviceId(), ContractStatusEnum.VIG, request.clientId(), request.paymentMethodId()));
		return toResponse(saved);
	}

	@Transactional
	public ContractResponse changeService(long contractId, ChangeServiceRequest request) {
		guard.requireCashierSession();
		ServiceContract current = contracts.findById(contractId)
				.orElseThrow(() -> new EntityNotFoundException("Contrato", contractId));
		current.assertCanChangeService();
		ServiceContract created = contracts.changeService(contractId, request.newServiceId());
		if (!Objects.equals(current.endAt(), created.endAt())) {
			throw new DomainException(ResponseCode.NEG_006, "La fecha fin del contrato renovado debe mantenerse");
		}
		return toResponse(created);
	}

	@Transactional
	public ContractResponse changePaymentMethod(long contractId, ChangePaymentRequest request) {
		guard.requireCashierSession();
		ServiceContract current = guard.requireOperableContract(contractId);
		paymentMethods.findById(request.paymentMethodId())
				.orElseThrow(() -> new EntityNotFoundException("Forma de pago", request.paymentMethodId()));
		return toResponse(contracts.save(current.changePaymentMethod(request.paymentMethodId())));
	}

	@Transactional
	public ContractResponse cancel(long contractId) {
		guard.requireCashierSession();
		ServiceContract current = contracts.findById(contractId)
				.orElseThrow(() -> new EntityNotFoundException("Contrato", contractId));
		return toResponse(contracts.save(current.cancel(java.time.Instant.now())));
	}

	private ContractResponse toResponse(ServiceContract contract) {
		return new ContractResponse(contract.id(), contract.startAt(), contract.endAt(), contract.serviceId(),
				contract.status().code(), contract.clientId(), contract.paymentMethodId());
	}
}
