package com.viamatica.caja.application.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.UserRequest;
import com.viamatica.caja.application.dto.UserResponse;
import com.viamatica.caja.application.dto.UserUpdateRequest;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.PlainPassword;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.UserRepository;
import com.viamatica.caja.domain.security.PasswordHasher;

@Service
public class UserService {

	private final UserRepository users;
	private final CurrentUser currentUser;
	private final PasswordHasher passwordHasher;
	private final AuthService auth;

	public UserService(UserRepository users, CurrentUser currentUser, PasswordHasher passwordHasher,
			AuthService auth) {
		this.users = users;
		this.currentUser = currentUser;
		this.passwordHasher = passwordHasher;
		this.auth = auth;
	}

	@Transactional(readOnly = true)
	public List<UserResponse> findAll(boolean includeInactive) {
		requireStaffReader();
		List<UserAccount> found = includeInactive ? users.findAllIncludingInactive() : users.findAll();
		return found.stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public UserResponse findById(long id) {
		requireStaffReader();
		return toResponse(users.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuario", id)));
	}

	@Transactional(readOnly = true)
	public List<UserResponse> findPending() {
		UserAccount actor = currentUser.require();
		if (actor.role() == RoleEnum.ADMINISTRADOR) {
			return users.findAll().stream().filter(user -> user.status() == UserStatusEnum.PEN).map(this::toResponse)
					.toList();
		}
		if (actor.role() == RoleEnum.GESTOR) {
			return users.findPendingCreatedBy(actor.id()).stream().map(this::toResponse).toList();
		}
		throw new DomainException(ResponseCode.AUT_004);
	}

	@Transactional
	public UserResponse create(UserRequest request) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR && actor.role() != RoleEnum.GESTOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		if (request.role() != RoleEnum.GESTOR && request.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004, "Solo se pueden crear gestores y cajeros");
		}
		if (users.existsByUsername(request.username())) {
			throw new DomainException(ResponseCode.NEG_001);
		}
		new PlainPassword(request.password());
		boolean approvedNow = actor.role() == RoleEnum.ADMINISTRADOR;
		UserAccount saved = users.save(UserAccount.restore(null, new Username(request.username()),
				new EmailAddress(request.email()), new HashedPassword(passwordHasher.hash(request.password())),
				request.role(), approvedNow ? UserStatusEnum.ACT : UserStatusEnum.PEN, Instant.now(), actor.id(),
				approvedNow ? actor.id() : null, approvedNow ? Instant.now() : null));
		return toResponse(saved);
	}

	@Transactional
	public UserResponse update(long id, UserUpdateRequest request) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		UserAccount current = users.findByIdIncludingInactive(id)
				.orElseThrow(() -> new EntityNotFoundException("Usuario", id));
		if (current.role() != RoleEnum.GESTOR && current.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004, "Solo se actualizan gestores y cajeros");
		}
		String email = request.email() == null || request.email().isBlank() ? current.email().value() : request.email();
		HashedPassword password = request.password() == null ? current.password()
				: new HashedPassword(passwordHasher.hash(new PlainPassword(request.password()).value()));
		UserStatusEnum status = request.status() == null ? current.status() : request.status();
		Long approvedBy = current.approvedBy();
		Instant approvedAt = current.approvedAt();
		if (status == UserStatusEnum.ACT && approvedBy == null) {
			approvedBy = actor.id();
			approvedAt = Instant.now();
		}
		if (status != UserStatusEnum.ACT && status != UserStatusEnum.PEN && status != UserStatusEnum.BLO
				&& status != UserStatusEnum.INA) {
			throw new DomainException(ResponseCode.VAL_001);
		}
		UserAccount saved = users.save(UserAccount.restore(current.id(), current.username(), new EmailAddress(email),
				password, current.role(), status, current.createdAt(), current.createdBy(), approvedBy, approvedAt));
		if (saved.status() != UserStatusEnum.ACT) {
			auth.logout(saved);
		}
		return toResponse(saved);
	}

	@Transactional
	public UserResponse approve(long id) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		UserAccount pending = users.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuario", id));
		return toResponse(users.save(pending.approve(actor.id(), Instant.now())));
	}

	@Transactional
	public void deactivate(long id) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		UserAccount target = users.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuario", id));
		if (target.role() != RoleEnum.GESTOR && target.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004, "Solo se desactivan gestores y cajeros");
		}
		users.deactivate(id);
		auth.logout(target);
	}

	private void requireStaffReader() {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR && actor.role() != RoleEnum.GESTOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
	}

	private UserResponse toResponse(UserAccount user) {
		return new UserResponse(user.id(), user.username().value(), user.email().value(), user.role().name(),
				user.status().code());
	}
}
