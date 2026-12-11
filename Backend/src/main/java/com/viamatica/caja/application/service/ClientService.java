package com.viamatica.caja.application.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.ClientRequest;
import com.viamatica.caja.application.dto.ClientResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;
import com.viamatica.caja.domain.repository.ClientRepository;

@Service
public class ClientService {

	private final ClientRepository clients;

	public ClientService(ClientRepository clients) {
		this.clients = clients;
	}

	@Transactional(readOnly = true)
	public List<ClientResponse> findAll(boolean includeInactive) {
		List<Client> found = includeInactive ? clients.findAllIncludingInactive() : clients.findAll();
		return found.stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public ClientResponse findById(long id) {
		return toResponse(clients.findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente", id)));
	}

	@Transactional(readOnly = true)
	public ClientResponse findByIdentification(String identification) {
		new Identification(identification);
		return toResponse(clients.findByIdentification(identification)
				.orElseThrow(() -> new EntityNotFoundException("Cliente", identification)));
	}

	@Transactional
	public ClientResponse create(ClientRequest request) {
		if (clients.findByIdentification(request.identification()).isPresent()) {
			throw new DomainException(ResponseCode.NEG_002);
		}
		Client saved = clients.save(toModel(null, request, null, ClientStatusEnum.ACT));
		return toResponse(saved);
	}

	@Transactional
	public ClientResponse update(long id, ClientRequest request) {
		Client current = clients.findById(id).orElseThrow(() -> new EntityNotFoundException("Cliente", id));
		clients.findByIdentification(request.identification()).filter(found -> !found.id().equals(id)).ifPresent(found -> {
			throw new DomainException(ResponseCode.NEG_002);
		});
		return toResponse(clients.save(toModel(current.id(), request, current.userId(), current.status())));
	}

	@Transactional
	public void deactivate(long id) {
		clients.deactivate(id);
	}

	@Transactional
	public ClientResponse activate(long id) {
		Client current = clients.findByIdIncludingInactive(id)
				.orElseThrow(() -> new EntityNotFoundException("Cliente", id));
		return toResponse(current.status() == ClientStatusEnum.ACT ? current : clients.save(current.activate()));
	}

	private Client toModel(Long id, ClientRequest request, Long userId, ClientStatusEnum status) {
		return Client.restore(id, request.name(), request.lastName(), new Identification(request.identification()),
				new EmailAddress(request.email()), new PhoneNumber(request.phoneNumber()),
				AddressLine.address(request.address()), AddressLine.reference(request.referenceAddress()), status,
				userId);
	}

	private ClientResponse toResponse(Client client) {
		return new ClientResponse(client.id(), client.name(), client.lastName(), client.identification().value(),
				client.email().value(), client.phoneNumber().value(), client.address().value(),
				client.reference().value(), client.status().code(), client.userId());
	}
}
