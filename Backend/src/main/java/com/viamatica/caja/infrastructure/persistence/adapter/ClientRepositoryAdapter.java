package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.ClientJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.ClientJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserJpaRepository;

@Repository
@Transactional(readOnly = true)
public class ClientRepositoryAdapter implements ClientRepository {

	private final ClientJpaRepository clients;
	private final UserJpaRepository users;
	private final TraceLogger traceLogger;

	public ClientRepositoryAdapter(ClientJpaRepository clients, UserJpaRepository users, TraceLogger traceLogger) {
		this.clients = clients;
		this.users = users;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<Client> findById(long id) {
		return clients.findById(id).map(this::toDomain);
	}

	@Override
	public Optional<Client> findByIdentification(String identification) {
		return clients.findByIdentification(identification).map(this::toDomain);
	}

	@Override
	public Optional<Client> findByUserId(long userId) {
		return clients.findByUser_Id(userId).map(this::toDomain);
	}

	@Override
	public List<Client> findAll() {
		return clients.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	public Optional<Client> findByIdIncludingInactive(long id) {
		return clients.findAnyById(id).map(this::toDomain);
	}

	@Override
	public List<Client> findAllIncludingInactive() {
		return clients.findAny().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public Client save(Client client) {
		ClientJpa entity = client.id() == null ? new ClientJpa()
				: clients.findAnyById(client.id()).orElseThrow(() -> new EntityNotFoundException("Cliente", client.id()));
		String previous = entity.getStatus();
		entity.setName(client.name());
		entity.setLastName(client.lastName());
		entity.setIdentification(client.identification().value());
		entity.setEmail(client.email().value());
		entity.setPhoneNumber(client.phoneNumber().value());
		entity.setAddress(client.address().value());
		entity.setReferenceAddress(client.reference().value());
		entity.setStatus(client.status().code());
		entity.setUser(client.userId() == null ? null : users.getReferenceById(client.userId()));
		try {
			ClientJpa saved = clients.saveAndFlush(entity);
			if (previous != null && !previous.equals(saved.getStatus())) {
				traceLogger.stateChange("client", saved.getId(), previous, saved.getStatus());
			}
			return toDomain(saved);
		} catch (DataAccessException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		Client current = findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente", id));
		if (current.status() == ClientStatusEnum.INA) {
			throw new EntityNotFoundException("Cliente", id);
		}
		save(current.deactivate());
	}

	private Client toDomain(ClientJpa entity) {
		return Client.restore(entity.getId(), entity.getName(), entity.getLastName(),
				new Identification(entity.getIdentification()), new EmailAddress(entity.getEmail()),
				new PhoneNumber(entity.getPhoneNumber()), AddressLine.address(entity.getAddress()),
				AddressLine.reference(entity.getReferenceAddress()), ClientStatusEnum.fromCode(entity.getStatus()),
				entity.getUser() == null ? null : entity.getUser().getId());
	}
}
