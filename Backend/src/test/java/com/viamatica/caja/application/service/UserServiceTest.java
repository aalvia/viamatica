package com.viamatica.caja.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.viamatica.caja.application.dto.UserRequest;
import com.viamatica.caja.application.dto.UserUpdateRequest;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.UserRepository;
import com.viamatica.caja.domain.security.PasswordHasher;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	private static final String HASH = "$2b$10$wvqG5Mk2x138n17pUFmcuuWbWSR0wLC1u5Sewnegq19IoUg.DVo/.";

	@Mock
	private UserRepository users;
	@Mock
	private CurrentUser currentUser;
	@Mock
	private PasswordHasher passwordHasher;
	@Mock
	private AuthService auth;
	@InjectMocks
	private UserService service;

	@Test
	void gestorCreatesCashierPendingWithoutApproval() {
		when(currentUser.require()).thenReturn(account(2L, RoleEnum.GESTOR, UserStatusEnum.ACT, 1L));
		when(users.existsByUsername("cajero999")).thenReturn(false);
		when(passwordHasher.hash("Cajero9999")).thenReturn(HASH);
		when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.create(new UserRequest("cajero999", "Cajero9999", "cajero999@viamatica.test", RoleEnum.CAJERO));

		ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
		verify(users).save(captor.capture());
		assertEquals(UserStatusEnum.PEN, captor.getValue().status());
		assertEquals(2L, captor.getValue().createdBy());
		assertNull(captor.getValue().approvedBy());
		assertNull(captor.getValue().approvedAt());
	}

	@Test
	void administratorCreatesGestorAlreadyApproved() {
		when(currentUser.require()).thenReturn(account(1L, RoleEnum.ADMINISTRADOR, UserStatusEnum.ACT, null));
		when(users.existsByUsername("gestor999")).thenReturn(false);
		when(passwordHasher.hash("Gestor9999")).thenReturn(HASH);
		when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.create(new UserRequest("gestor999", "Gestor9999", "gestor999@viamatica.test", RoleEnum.GESTOR));

		ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
		verify(users).save(captor.capture());
		assertEquals(UserStatusEnum.ACT, captor.getValue().status());
		assertEquals(1L, captor.getValue().approvedBy());
		assertNotNull(captor.getValue().approvedAt());
	}

	@Test
	void administratorApprovesUserCreatedByGestor() {
		UserAccount pending = account(9L, RoleEnum.CAJERO, UserStatusEnum.PEN, 2L);
		when(currentUser.require()).thenReturn(account(1L, RoleEnum.ADMINISTRADOR, UserStatusEnum.ACT, null));
		when(users.findById(9L)).thenReturn(java.util.Optional.of(pending));
		when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.approve(9L);

		ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
		verify(users).save(captor.capture());
		assertEquals(UserStatusEnum.ACT, captor.getValue().status());
		assertEquals(1L, captor.getValue().approvedBy());
		assertNotNull(captor.getValue().approvedAt());
	}

	@Test
	void blockingACashierEndsHisSessions() {
		when(currentUser.require()).thenReturn(account(1L, RoleEnum.ADMINISTRADOR, UserStatusEnum.ACT, null));
		when(users.findByIdIncludingInactive(7L))
				.thenReturn(java.util.Optional.of(account(7L, RoleEnum.CAJERO, UserStatusEnum.ACT, 1L)));
		when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		service.update(7L, new UserUpdateRequest(null, null, UserStatusEnum.BLO));

		ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
		verify(auth).logout(captor.capture());
		assertEquals(UserStatusEnum.BLO, captor.getValue().status());
	}

	@Test
	void gestorCannotApproveUsers() {
		when(currentUser.require()).thenReturn(account(2L, RoleEnum.GESTOR, UserStatusEnum.ACT, 1L));
		DomainException exception = assertThrows(DomainException.class, () -> service.approve(9L));
		assertEquals(ResponseCode.AUT_004, exception.responseCode());
		verify(users, never()).save(any());
	}

	private static UserAccount account(Long id, RoleEnum role, UserStatusEnum status, Long createdBy) {
		boolean approved = status == UserStatusEnum.ACT;
		return UserAccount.restore(id, new Username("usuario" + id), new EmailAddress("user" + id + "@viamatica.test"),
				new HashedPassword(HASH), role, status, Instant.parse("2026-11-02T14:00:00Z"), createdBy,
				approved ? 1L : null, approved ? Instant.parse("2026-11-02T14:05:00Z") : null);
	}
}
