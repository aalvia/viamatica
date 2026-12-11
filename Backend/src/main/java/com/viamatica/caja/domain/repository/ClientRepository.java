package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.Client;

public interface ClientRepository {

	Optional<Client> findById(long id);

	Optional<Client> findByIdentification(String identification);

	Optional<Client> findByUserId(long userId);

	List<Client> findAll();

	Client save(Client client);

	void deactivate(long id);
}
