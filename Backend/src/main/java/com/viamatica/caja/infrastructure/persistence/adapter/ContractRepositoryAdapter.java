package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.enums.ContractStatusEnum;
import com.viamatica.caja.domain.repository.ContractRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.ContractJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.ClientJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ContractJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ContractStatusJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.PaymentMethodJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ServiceJpaRepository;

import jakarta.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
public class ContractRepositoryAdapter implements ContractRepository {

	private final ContractJpaRepository contracts;
	private final ContractStatusJpaRepository statuses;
	private final ServiceJpaRepository services;
	private final ClientJpaRepository clients;
	private final PaymentMethodJpaRepository methods;
	private final EntityManager entityManager;
	private final TraceLogger traceLogger;

	public ContractRepositoryAdapter(ContractJpaRepository contracts, ContractStatusJpaRepository statuses,
			ServiceJpaRepository services, ClientJpaRepository clients, PaymentMethodJpaRepository methods,
			EntityManager entityManager, TraceLogger traceLogger) {
		this.contracts = contracts;
		this.statuses = statuses;
		this.services = services;
		this.clients = clients;
		this.methods = methods;
		this.entityManager = entityManager;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<ServiceContract> findById(long id) {
		return contracts.findById(id).map(this::toDomain);
	}

	@Override
	public List<ServiceContract> findActiveByClient(long clientId) {
		return contracts.findByClient_Id(clientId).stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public ServiceContract save(ServiceContract contract) {
		ContractJpa entity = contract.id() == null ? new ContractJpa()
				: contracts.findById(contract.id())
						.orElseThrow(() -> new EntityNotFoundException("Contrato", contract.id()));
		String previous = entity.getStatus() == null ? null : entity.getStatus().getId();
		entity.setStartAt(contract.startAt());
		entity.setEndAt(contract.endAt());
		entity.setService(services.getReferenceById(contract.serviceId()));
		entity.setClient(clients.getReferenceById(contract.clientId()));
		entity.setPaymentMethod(methods.getReferenceById(contract.paymentMethodId()));
		entity.setStatus(statuses.findById(contract.status().code())
				.orElseThrow(() -> new EntityNotFoundException("Estado de contrato", contract.status())));
		try {
			ContractJpa saved = contracts.saveAndFlush(entity);
			if (previous != null && !previous.equals(saved.getStatus().getId())) {
				traceLogger.stateChange("contract", saved.getId(), previous, saved.getStatus().getId());
			}
			return toDomain(saved);
		} catch (DataAccessException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	@Transactional
	public ServiceContract changeService(long contractId, long newServiceId) {
		ContractJpa current = contracts.findById(contractId)
				.orElseThrow(() -> new EntityNotFoundException("Contrato", contractId));
		toDomain(current).assertCanChangeService();
		long clientId = current.getClient().getId();
		try {
			entityManager.createNativeQuery("CALL sp_cambiar_servicio_contrato(:contractId, :serviceId)")
					.setParameter("contractId", contractId)
					.setParameter("serviceId", newServiceId)
					.executeUpdate();
		} catch (RuntimeException exception) {
			throw PersistenceExceptions.translate(exception);
		}
		entityManager.clear();
		traceLogger.stateChange("contract", contractId, ContractStatusEnum.VIG.code(), ContractStatusEnum.SUS.code());
		ContractJpa created = contracts.findFirstByClient_IdAndStatus_IdOrderByIdDesc(clientId, ContractStatusEnum.REN.code())
				.orElseThrow(() -> new EntityNotFoundException("Contrato renovado", clientId));
		traceLogger.stateChange("contract", created.getId(), null, ContractStatusEnum.REN.code());
		return toDomain(created);
	}

	private ServiceContract toDomain(ContractJpa entity) {
		return ServiceContract.restore(entity.getId(), entity.getStartAt(), entity.getEndAt(), entity.getService().getId(),
				ContractStatusEnum.fromCode(entity.getStatus().getId()), entity.getClient().getId(),
				entity.getPaymentMethod().getId());
	}
}
