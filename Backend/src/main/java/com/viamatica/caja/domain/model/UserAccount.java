package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Username;

public final class UserAccount {

	private final Long id;
	private final Username username;
	private final EmailAddress email;
	private final HashedPassword password;
	private final RoleEnum role;
	private final UserStatusEnum status;
	private final Instant createdAt;
	private final Long createdBy;
	private final Long approvedBy;
	private final Instant approvedAt;

	private UserAccount(Long id, Username username, EmailAddress email, HashedPassword password, RoleEnum role,
			UserStatusEnum status, Instant createdAt, Long createdBy, Long approvedBy, Instant approvedAt) {
		if ((approvedBy == null) != (approvedAt == null)) {
			throw new DomainException(ResponseCode.VAL_001, "La aprobación requiere usuario y fecha");
		}
		this.id = id;
		this.username = username;
		this.email = email;
		this.password = password;
		this.role = role;
		this.status = status;
		this.createdAt = createdAt;
		this.createdBy = createdBy;
		this.approvedBy = approvedBy;
		this.approvedAt = approvedAt;
	}

	public static UserAccount restore(Long id, Username username, EmailAddress email, HashedPassword password,
			RoleEnum role, UserStatusEnum status, Instant createdAt, Long createdBy, Long approvedBy,
			Instant approvedAt) {
		return new UserAccount(id, username, email, password, role, status, createdAt, createdBy, approvedBy,
				approvedAt);
	}

	public UserAccount approve(long approverId, Instant when) {
		if (status != UserStatusEnum.PEN) {
			throw new DomainException(ResponseCode.AUT_005, "Solo se aprueba un usuario pendiente");
		}
		return new UserAccount(id, username, email, password, role, UserStatusEnum.ACT, createdAt, createdBy,
				approverId, when);
	}

	public UserAccount deactivate() {
		return withStatus(UserStatusEnum.INA);
	}

	public UserAccount block() {
		return withStatus(UserStatusEnum.BLO);
	}

	private UserAccount withStatus(UserStatusEnum newStatus) {
		return new UserAccount(id, username, email, password, role, newStatus, createdAt, createdBy, approvedBy,
				approvedAt);
	}

	public Long id() {
		return id;
	}

	public Username username() {
		return username;
	}

	public EmailAddress email() {
		return email;
	}

	public HashedPassword password() {
		return password;
	}

	public RoleEnum role() {
		return role;
	}

	public UserStatusEnum status() {
		return status;
	}

	public Instant createdAt() {
		return createdAt;
	}

	public Long createdBy() {
		return createdBy;
	}

	public Long approvedBy() {
		return approvedBy;
	}

	public Instant approvedAt() {
		return approvedAt;
	}
}
