package com.viamatica.caja.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CashServiceTest {

	private static final String HASH = "$2b$10$wvqG5Mk2x138n17pUFmcuuWbWSR0wLC1u5Sewnegq19IoUg.DVo/.";

	@Mock
	private CashRepository cashes;
	@Mock
	private UserRepository users;
	@Mock
	private CurrentUser currentUser;
	@InjectMocks
	private CashService service;

	@Test
	void rejectsAThirdCashierOnTheSameRegister() {
		when(cashes.findById(1L)).thenReturn(Optional.of(CashRegister.restore(1L, "Caja Matriz Centro", true)));
		when(users.findById(5L)).thenReturn(Optional.of(cashier(5L)));
		when(cashes.findAssignment(5L, 1L)).thenReturn(Optional.empty());
		when(cashes.findActiveAssignments(1L)).thenReturn(List.of(CashAssignment.assign(3L, 1L), CashAssignment.assign(4L, 1L)));

		DomainException exception = assertThrows(DomainException.class, () -> service.assign(1L, 5L));

		assertEquals(ResponseCode.NEG_003, exception.responseCode());
		verify(cashes, never()).assign(any());
	}

	@Test
	void rejectsOpeningASessionWhenAnotherCashierAlreadyOperatesTheRegister() {
		when(currentUser.require()).thenReturn(cashier(3L));
		when(cashes.findAssignment(3L, 1L)).thenReturn(Optional.of(CashAssignment.assign(3L, 1L)));
		when(cashes.findActiveAssignments(1L)).thenReturn(List.of(CashAssignment.assign(3L, 1L),
				CashAssignment.assign(4L, 1L).openSession(Instant.parse("2026-12-11T15:00:00Z"))));

		DomainException exception = assertThrows(DomainException.class, () -> service.openSession(1L));

		assertEquals(ResponseCode.NEG_004, exception.responseCode());
		verify(cashes, never()).saveAssignment(any());
	}

	@Test
	void opensTheSessionWhenTheRegisterIsFree() {
		when(currentUser.require()).thenReturn(cashier(3L));
		when(cashes.findAssignment(3L, 1L)).thenReturn(Optional.of(CashAssignment.assign(3L, 1L)));
		when(cashes.findActiveAssignments(1L)).thenReturn(List.of(CashAssignment.assign(3L, 1L), CashAssignment.assign(4L, 1L)));
		when(cashes.saveAssignment(any())).thenAnswer(invocation -> invocation.getArgument(0));

		var response = service.openSession(1L);

		assertTrue(response.sessionActive());
		assertEquals(3L, response.userId());
	}

	private static UserAccount cashier(long id) {
		return UserAccount.restore(id, new Username("cajero" + id + "1"), new EmailAddress("cajero" + id + "@viamatica.test"),
				new HashedPassword(HASH), RoleEnum.CAJERO, UserStatusEnum.ACT, Instant.parse("2026-11-02T14:00:00Z"), 1L,
				1L, Instant.parse("2026-11-02T14:05:00Z"));
	}
}
