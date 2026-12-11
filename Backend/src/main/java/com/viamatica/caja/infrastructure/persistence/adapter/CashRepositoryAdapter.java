package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.CashJpa;
import com.viamatica.caja.infrastructure.persistence.entity.UserCashId;
import com.viamatica.caja.infrastructure.persistence.entity.UserCashJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.CashJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserCashJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserJpaRepository;

@Repository
@Transactional(readOnly = true)
public class CashRepositoryAdapter implements CashRepository {

	private final CashJpaRepository cashes;
	private final UserCashJpaRepository assignments;
	private final UserJpaRepository users;
	private final TraceLogger traceLogger;

	public CashRepositoryAdapter(CashJpaRepository cashes, UserCashJpaRepository assignments, UserJpaRepository users,
			TraceLogger traceLogger) {
		this.cashes = cashes;
		this.assignments = assignments;
		this.users = users;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<CashRegister> findById(long id) {
		return cashes.findById(id).map(this::toDomain);
	}

	@Override
	public List<CashRegister> findAll() {
		return cashes.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public CashRegister save(CashRegister cashRegister) {
		CashJpa entity = cashRegister.id() == null ? new CashJpa()
				: cashes.findById(cashRegister.id())
						.orElseThrow(() -> new EntityNotFoundException("Caja", cashRegister.id()));
		boolean previous = entity.isActive();
		entity.setDescription(cashRegister.description());
		entity.setActive(cashRegister.active());
		CashJpa saved = cashes.saveAndFlush(entity);
		if (cashRegister.id() != null && previous != saved.isActive()) {
			traceLogger.stateChange("cash", saved.getId(), String.valueOf(previous), String.valueOf(saved.isActive()));
		}
		return toDomain(saved);
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		CashRegister current = findById(id).orElseThrow(() -> new EntityNotFoundException("Caja", id));
		save(current.deactivate());
	}

	@Override
	@Transactional
	public CashAssignment assign(CashAssignment assignment) {
		return saveAssignment(assignment);
	}

	@Override
	public Optional<CashAssignment> findAssignment(long userId, long cashId) {
		return assignments.findById_UserIdAndId_CashId(userId, cashId).map(this::toDomain);
	}

	@Override
	public List<CashAssignment> findActiveAssignments(long cashId) {
		return assignments.findById_CashId(cashId).stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public CashAssignment saveAssignment(CashAssignment assignment) {
		UserCashJpa entity = assignments.findAny(assignment.userId(), assignment.cashId()).orElseGet(UserCashJpa::new);
		boolean previousSession = entity.isSessionActive();
		if (entity.getId() == null) {
			entity.setId(new UserCashId(assignment.userId(), assignment.cashId()));
			entity.setUser(users.getReferenceById(assignment.userId()));
			entity.setCash(cashes.getReferenceById(assignment.cashId()));
		}
		entity.setActive(assignment.active());
		entity.setSessionActive(assignment.sessionActive());
		entity.setSessionStartedAt(assignment.sessionStartedAt());
		try {
			UserCashJpa saved = assignments.saveAndFlush(entity);
			if (previousSession != saved.isSessionActive()) {
				traceLogger.stateChange("usercash", saved.getId().getCashId(), String.valueOf(previousSession),
						String.valueOf(saved.isSessionActive()));
			}
			return toDomain(saved);
		} catch (DataAccessException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	@Transactional
	public void deactivateAssignment(long userId, long cashId) {
		CashAssignment current = findAssignment(userId, cashId)
				.orElseThrow(() -> new EntityNotFoundException("Asignación de caja", userId + "-" + cashId));
		saveAssignment(current.deactivate());
		traceLogger.stateChange("usercash", cashId, "active", "inactive");
	}

	private CashRegister toDomain(CashJpa entity) {
		return CashRegister.restore(entity.getId(), entity.getDescription(), entity.isActive());
	}

	private CashAssignment toDomain(UserCashJpa entity) {
		return CashAssignment.restore(entity.getId().getUserId(), entity.getId().getCashId(), entity.isActive(),
				entity.isSessionActive(), entity.getSessionStartedAt());
	}
}
