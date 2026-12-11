package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.AttentionTypeJpa;

public interface AttentionTypeJpaRepository extends JpaRepository<AttentionTypeJpa, Long> {
}
