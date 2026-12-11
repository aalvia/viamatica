package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;

public interface CashRepository {

	Optional<CashRegister> findById(long id);

	List<CashRegister> findAll();

	CashRegister save(CashRegister cashRegister);

	void deactivate(long id);

	CashAssignment assign(CashAssignment assignment);

	Optional<CashAssignment> findAssignment(long userId, long cashId);

	List<CashAssignment> findActiveAssignments(long cashId);

	CashAssignment saveAssignment(CashAssignment assignment);

	void deactivateAssignment(long userId, long cashId);
}
