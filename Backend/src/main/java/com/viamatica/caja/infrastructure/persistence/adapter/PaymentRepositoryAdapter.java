package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Payment;
import com.viamatica.caja.domain.model.vo.Money;
import com.viamatica.caja.domain.repository.PaymentRepository;
import com.viamatica.caja.infrastructure.persistence.entity.PaymentJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.ClientJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ContractJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.PaymentJpaRepository;

@Repository
@Transactional(readOnly = true)
public class PaymentRepositoryAdapter implements PaymentRepository {

	private final PaymentJpaRepository payments;
	private final ClientJpaRepository clients;
	private final ContractJpaRepository contracts;

	public PaymentRepositoryAdapter(PaymentJpaRepository payments, ClientJpaRepository clients,
			ContractJpaRepository contracts) {
		this.payments = payments;
		this.clients = clients;
		this.contracts = contracts;
	}

	@Override
	public Optional<Payment> findById(long id) {
		return payments.findById(id).map(this::toDomain);
	}

	@Override
	public List<Payment> findByClient(long clientId) {
		return payments.findByClient_Id(clientId).stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public Payment save(Payment payment) {
		PaymentJpa entity = payment.id() == null ? new PaymentJpa()
				: payments.findById(payment.id()).orElseThrow(() -> new EntityNotFoundException("Pago", payment.id()));
		entity.setPaidAt(payment.paidAt());
		entity.setAmount(payment.amount().amount());
		entity.setClient(clients.getReferenceById(payment.clientId()));
		entity.setContract(contracts.getReferenceById(payment.contractId()));
		return toDomain(payments.saveAndFlush(entity));
	}

	private Payment toDomain(PaymentJpa entity) {
		return Payment.restore(entity.getId(), entity.getPaidAt(), new Money(entity.getAmount()),
				entity.getClient().getId(), entity.getContract().getId());
	}
}
