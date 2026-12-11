package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.UserAccount;

public interface UserRepository {

	Optional<UserAccount> findById(long id);

	Optional<UserAccount> findByUsername(String username);

	boolean existsByUsername(String username);

	List<UserAccount> findAll();

	Optional<UserAccount> findByIdIncludingInactive(long id);

	List<UserAccount> findAllIncludingInactive();

	List<UserAccount> findPendingCreatedBy(long gestorId);

	UserAccount save(UserAccount user);

	void deactivate(long id);
}
