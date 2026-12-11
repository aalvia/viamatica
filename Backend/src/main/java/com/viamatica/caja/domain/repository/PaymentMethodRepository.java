package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.PaymentMethod;

public interface PaymentMethodRepository {

	Optional<PaymentMethod> findById(long id);

	List<PaymentMethod> findAll();

	PaymentMethod save(PaymentMethod paymentMethod);

	void deactivate(long id);
}
