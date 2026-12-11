package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.Payment;

public interface PaymentRepository {

	Optional<Payment> findById(long id);

	List<Payment> findByClient(long clientId);

	Payment save(Payment payment);
}
