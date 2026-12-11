package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.AttentionStatusJpa;

public interface AttentionStatusJpaRepository extends JpaRepository<AttentionStatusJpa, String> {
}
