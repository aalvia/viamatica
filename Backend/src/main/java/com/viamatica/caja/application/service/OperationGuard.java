package com.viamatica.caja.application.service;

import org.springframework.stereotype.Component;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.domain.repository.ContractRepository;
import com.viamatica.caja.domain.repository.UserRepository;

@Component
public class OperationGuard {

	private final CurrentUser currentUser;
	private final UserRepository users;
	private final ClientRepository clients;
	private final ContractRepository contracts;
	private final CashRepository cashes;

	public OperationGuard(CurrentUser currentUser, UserRepository users, ClientRepository clients,
			ContractRepository contracts, CashRepository cashes) {
		this.currentUser = currentUser;
		this.users = users;
		this.clients = clients;
		this.contracts = contracts;
		this.cashes = cashes;
	}

	public void requireCashierSession() {
		UserAccount cashier = currentUser.require();
		if (cashier.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		for (CashRegister cash : cashes.findAll()) {
			for (CashAssignment assignment : cashes.findActiveAssignments(cash.id())) {
				if (assignment.userId() == cashier.id() && assignment.sessionActive()) {
					return;
				}
			}
		}
		throw new DomainException(ResponseCode.NEG_004, "Debe abrir la sesión de su caja antes de operar");
	}

	public void requireCashierSessionOn(Long cashId) {
		if (cashId == null) {
			throw new DomainException(ResponseCode.NEG_018);
		}
		UserAccount cashier = currentUser.require();
		if (cashier.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		boolean operating = cashes.findAssignment(cashier.id(), cashId).filter(CashAssignment::sessionActive)
				.isPresent();
		if (!operating) {
			throw new DomainException(ResponseCode.NEG_004, "Abra la sesión de la caja del turno antes de atenderlo");
		}
	}

	public Client requireClientReady(long clientId) {
		Client client = clients.findById(clientId).orElseThrow(() -> new EntityNotFoundException("Cliente", clientId));
		if (client.status() == ClientStatusEnum.INA) {
			throw new DomainException(ResponseCode.NEG_017);
		}
		if (client.userId() != null) {
			users.findById(client.userId()).ifPresent(owner -> {
				if (owner.role() == RoleEnum.CLIENTE && owner.status() == UserStatusEnum.PEN) {
					throw new DomainException(ResponseCode.AUT_005,
							"Debe solicitar el turno de contratación para finalizar el registro");
				}
			});
		}
		return client;
	}

	public ServiceContract requireOperableContract(long contractId) {
		ServiceContract contract = contracts.findById(contractId)
				.orElseThrow(() -> new EntityNotFoundException("Contrato", contractId));
		if (!contract.status().isOperable()) {
			throw new DomainException(ResponseCode.NEG_010);
		}
		return contract;
	}
}
