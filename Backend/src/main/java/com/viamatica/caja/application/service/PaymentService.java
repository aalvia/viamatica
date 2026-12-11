package com.viamatica.caja.application.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.PaymentRequest;
import com.viamatica.caja.application.dto.PaymentResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.Payment;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.Money;
import com.viamatica.caja.domain.repository.PaymentRepository;

@Service
public class PaymentService {

	private final PaymentRepository payments;
	private final OperationGuard guard;

	public PaymentService(PaymentRepository payments, OperationGuard guard) {
		this.payments = payments;
		this.guard = guard;
	}

	@Transactional(readOnly = true)
	public List<PaymentResponse> findByClient(long clientId) {
		guard.requireClientReady(clientId);
		return payments.findByClient(clientId).stream().map(this::toResponse).toList();
	}

	@Transactional
	public PaymentResponse register(PaymentRequest request) {
		guard.requireCashierSession();
		guard.requireClientReady(request.clientId());
		ServiceContract contract = guard.requireOperableContract(request.contractId());
		if (contract.clientId() != request.clientId()) {
			throw new DomainException(ResponseCode.NEG_010);
		}
		Payment saved = payments.save(Payment.restore(null, Instant.now(), new Money(request.amount()).positive(),
				request.clientId(), request.contractId()));
		return toResponse(saved);
	}

	private PaymentResponse toResponse(Payment payment) {
		return new PaymentResponse(payment.id(), payment.paidAt(), payment.amount().amount(), payment.clientId(),
				payment.contractId());
	}
}
