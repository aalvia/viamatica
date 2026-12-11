package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.PaymentMethod;
import com.viamatica.caja.domain.repository.PaymentMethodRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.entity.PaymentMethodJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.PaymentMethodJpaRepository;

@Repository
@Transactional(readOnly = true)
public class PaymentMethodRepositoryAdapter implements PaymentMethodRepository {

	private final PaymentMethodJpaRepository methods;
	private final TraceLogger traceLogger;

	public PaymentMethodRepositoryAdapter(PaymentMethodJpaRepository methods, TraceLogger traceLogger) {
		this.methods = methods;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<PaymentMethod> findById(long id) {
		return methods.findById(id).map(this::toDomain);
	}

	@Override
	public List<PaymentMethod> findAll() {
		return methods.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public PaymentMethod save(PaymentMethod paymentMethod) {
		PaymentMethodJpa entity = paymentMethod.id() == null ? new PaymentMethodJpa()
				: methods.findById(paymentMethod.id())
						.orElseThrow(() -> new EntityNotFoundException("Forma de pago", paymentMethod.id()));
		boolean previous = entity.isActive();
		entity.setDescription(paymentMethod.description());
		entity.setActive(paymentMethod.active());
		PaymentMethodJpa saved = methods.saveAndFlush(entity);
		if (paymentMethod.id() != null && previous != saved.isActive()) {
			traceLogger.stateChange("methodpayment", saved.getId(), String.valueOf(previous),
					String.valueOf(saved.isActive()));
		}
		return toDomain(saved);
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		PaymentMethod current = findById(id).orElseThrow(() -> new EntityNotFoundException("Forma de pago", id));
		save(current.deactivate());
	}

	private PaymentMethod toDomain(PaymentMethodJpa entity) {
		return PaymentMethod.restore(entity.getId(), entity.getDescription(), entity.isActive());
	}
}
