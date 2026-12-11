package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.TurnJpa;

public interface TurnJpaRepository extends JpaRepository<TurnJpa, Long> {
}
