package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.ContractJpa;

public interface ContractJpaRepository extends JpaRepository<ContractJpa, Long> {

	List<ContractJpa> findByClient_Id(Long clientId);

	Optional<ContractJpa> findFirstByClient_IdAndStatus_IdOrderByIdDesc(Long clientId, String statusId);
}
