package com.viamatica.caja.application.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.CashAssignmentResponse;
import com.viamatica.caja.application.dto.CashRequest;
import com.viamatica.caja.application.dto.CashResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.UserRepository;

@Service
public class CashService {

	private final CashRepository cashes;
	private final UserRepository users;
	private final CurrentUser currentUser;

	public CashService(CashRepository cashes, UserRepository users, CurrentUser currentUser) {
		this.cashes = cashes;
		this.users = users;
		this.currentUser = currentUser;
	}

	@Transactional(readOnly = true)
	public List<CashResponse> findAll() {
		return cashes.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional
	public CashResponse create(CashRequest request) {
		return toResponse(cashes.save(CashRegister.restore(null, request.description(), true)));
	}

	@Transactional
	public void deactivate(long id) {
		cashes.deactivate(id);
	}

	@Transactional
	public CashAssignmentResponse assign(long cashId, long userId) {
		cashes.findById(cashId).orElseThrow(() -> new EntityNotFoundException("Caja", cashId));
		UserAccount cashier = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("Usuario", userId));
		if (cashier.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.NEG_005);
		}
		if (cashier.status() != UserStatusEnum.ACT) {
			throw new DomainException(ResponseCode.NEG_005, "Solo se asigna a la caja un cajero activo");
		}
		if (cashes.findAssignment(userId, cashId).filter(CashAssignment::active).isPresent()) {
			return toResponse(cashes.findAssignment(userId, cashId).orElseThrow());
		}
		long assigned = cashes.findActiveAssignments(cashId).stream().filter(CashAssignment::active).count();
		if (assigned >= 2) {
			throw new DomainException(ResponseCode.NEG_003);
		}
		return toResponse(cashes.assign(CashAssignment.assign(userId, cashId)));
	}

	@Transactional
	public void unassign(long cashId, long userId) {
		cashes.deactivateAssignment(userId, cashId);
	}

	@Transactional(readOnly = true)
	public List<CashAssignmentResponse> assignments(long cashId) {
		cashes.findById(cashId).orElseThrow(() -> new EntityNotFoundException("Caja", cashId));
		return cashes.findActiveAssignments(cashId).stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<CashAssignmentResponse> mine() {
		UserAccount cashier = currentUser.require();
		return cashes.findAll().stream()
				.flatMap(cash -> cashes.findAssignment(cashier.id(), cash.id()).stream())
				.map(this::toResponse)
				.toList();
	}

	@Transactional
	public CashAssignmentResponse openSession(long cashId) {
		UserAccount cashier = currentUser.require();
		if (cashier.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		CashAssignment mine = cashes.findAssignment(cashier.id(), cashId)
				.orElseThrow(() -> new EntityNotFoundException("Asignación de caja", cashId));
		boolean occupied = cashes.findActiveAssignments(cashId).stream()
				.anyMatch(assignment -> assignment.sessionActive() && assignment.userId() != cashier.id());
		if (occupied) {
			throw new DomainException(ResponseCode.NEG_004);
		}
		return toResponse(cashes.saveAssignment(mine.openSession(Instant.now())));
	}

	@Transactional
	public CashAssignmentResponse closeSession(long cashId) {
		UserAccount cashier = currentUser.require();
		CashAssignment mine = cashes.findAssignment(cashier.id(), cashId)
				.orElseThrow(() -> new EntityNotFoundException("Asignación de caja", cashId));
		return toResponse(cashes.saveAssignment(mine.closeSession()));
	}

	private CashResponse toResponse(CashRegister cash) {
		return new CashResponse(cash.id(), cash.description(), cash.active());
	}

	private CashAssignmentResponse toResponse(CashAssignment assignment) {
		return new CashAssignmentResponse(assignment.userId(), assignment.cashId(), assignment.active(),
				assignment.sessionActive(), assignment.sessionStartedAt());
	}
}
