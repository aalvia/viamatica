package com.viamatica.caja.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.UserRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.UserJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.RoleJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserStatusJpaRepository;

@Repository
@Transactional(readOnly = true)
public class UserRepositoryAdapter implements UserRepository {

	private final UserJpaRepository users;
	private final RoleJpaRepository roles;
	private final UserStatusJpaRepository statuses;
	private final TraceLogger traceLogger;

	public UserRepositoryAdapter(UserJpaRepository users, RoleJpaRepository roles, UserStatusJpaRepository statuses,
			TraceLogger traceLogger) {
		this.users = users;
		this.roles = roles;
		this.statuses = statuses;
		this.traceLogger = traceLogger;
	}

	@Override
	public java.util.Optional<UserAccount> findById(long id) {
		return users.findById(id).map(this::toDomain);
	}

	@Override
	public java.util.Optional<UserAccount> findByUsername(String username) {
		return users.findByUsername(username).map(this::toDomain);
	}

	@Override
	public boolean existsByUsername(String username) {
		return users.existsByUsername(username);
	}

	@Override
	public List<UserAccount> findAll() {
		return users.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	public java.util.Optional<UserAccount> findByIdIncludingInactive(long id) {
		return users.findAnyById(id).map(this::toDomain);
	}

	@Override
	public List<UserAccount> findAllIncludingInactive() {
		return users.findAny().stream().map(this::toDomain).toList();
	}

	@Override
	public List<UserAccount> findPendingCreatedBy(long gestorId) {
		return users.findByCreatedBy_IdAndStatus_Id(gestorId, UserStatusEnum.PEN.code()).stream().map(this::toDomain)
				.toList();
	}

	@Override
	@Transactional
	public UserAccount save(UserAccount user) {
		UserJpa entity = user.id() == null ? new UserJpa()
				: users.findAnyById(user.id()).orElseThrow(() -> new EntityNotFoundException("Usuario", user.id()));
		String previous = entity.getStatus() == null ? null : entity.getStatus().getId();
		entity.setUsername(user.username().value());
		entity.setEmail(user.email().value());
		entity.setPassword(user.password().value());
		entity.setRole(roles.findByName(user.role().name())
				.orElseThrow(() -> new EntityNotFoundException("Rol", user.role())));
		entity.setStatus(statuses.findById(user.status().code())
				.orElseThrow(() -> new EntityNotFoundException("Estado de usuario", user.status())));
		entity.setCreatedAt(user.createdAt() == null ? Instant.now() : user.createdAt());
		entity.setApprovedAt(user.approvedAt());
		entity.setCreatedBy(user.createdBy() == null ? null : users.getReferenceById(user.createdBy()));
		entity.setApprovedBy(user.approvedBy() == null ? null : users.getReferenceById(user.approvedBy()));
		try {
			UserJpa saved = users.saveAndFlush(entity);
			if (previous != null && !previous.equals(saved.getStatus().getId())) {
				traceLogger.stateChange("user", saved.getId(), previous, saved.getStatus().getId());
			}
			return toDomain(saved);
		} catch (DataAccessException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		UserAccount current = findById(id).orElseThrow(() -> new EntityNotFoundException("Usuario", id));
		save(current.deactivate());
	}

	private UserAccount toDomain(UserJpa entity) {
		return UserAccount.restore(entity.getId(), new Username(entity.getUsername()), new EmailAddress(entity.getEmail()),
				new HashedPassword(entity.getPassword()), RoleEnum.fromName(entity.getRole().getName()),
				UserStatusEnum.fromCode(entity.getStatus().getId()), entity.getCreatedAt(),
				entity.getCreatedBy() == null ? null : entity.getCreatedBy().getId(),
				entity.getApprovedBy() == null ? null : entity.getApprovedBy().getId(), entity.getApprovedAt());
	}
}
