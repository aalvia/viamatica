package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.ContractStatusJpa;

public interface ContractStatusJpaRepository extends JpaRepository<ContractStatusJpa, String> {
}
