package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.CashJpa;

public interface CashJpaRepository extends JpaRepository<CashJpa, Long> {
}
