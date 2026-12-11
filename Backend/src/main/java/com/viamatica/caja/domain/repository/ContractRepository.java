package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.ServiceContract;

public interface ContractRepository {

	Optional<ServiceContract> findById(long id);

	List<ServiceContract> findActiveByClient(long clientId);

	ServiceContract save(ServiceContract contract);

	ServiceContract changeService(long contractId, long newServiceId);
}
