package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.PaymentJpa;

public interface PaymentJpaRepository extends JpaRepository<PaymentJpa, Long> {

	List<PaymentJpa> findByClient_Id(Long clientId);
}
