package com.viamatica.caja.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.viamatica.caja.application.dto.AttendTurnRequest;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;
import com.viamatica.caja.domain.model.vo.TurnCode;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.domain.repository.TurnRepository;

@ExtendWith(MockitoExtension.class)
class TurnServiceTest {

	@Mock
	private TurnRepository turns;
	@Mock
	private CashRepository cashes;
	@Mock
	private ClientRepository clients;
	@Mock
	private CurrentUser currentUser;
	@Mock
	private OperationGuard guard;
	@InjectMocks
	private TurnService service;

	@Test
	void attendingATurnStartsTheAttentionForTheClient() {
		when(turns.findById(20L)).thenReturn(Optional.of(paymentTurn()));
		when(turns.findAttentionByTurn(20L)).thenReturn(Optional.empty());
		when(guard.requireClientReady(8L)).thenReturn(client());
		when(turns.saveAttention(any())).thenAnswer(invocation -> invocation.getArgument(0));

		var response = service.attend(20L, new AttendTurnRequest(8L));

		verify(guard).requireCashierSessionOn(1L);
		assertEquals("CUR", response.status());
		assertEquals(8L, response.clientId());
		assertEquals(1L, response.cashId());
	}

	@Test
	void aTurnIsAttendedOnlyOnce() {
		when(turns.findById(20L)).thenReturn(Optional.of(paymentTurn()));
		when(turns.findAttentionByTurn(20L))
				.thenReturn(Optional.of(Attention.restore(5L, 20L, 8L, 2L, AttentionStatusEnum.CUR)));

		DomainException exception = assertThrows(DomainException.class,
				() -> service.attend(20L, new AttendTurnRequest(8L)));

		assertEquals(ResponseCode.NEG_018, exception.responseCode());
		verify(turns, never()).saveAttention(any());
	}

	@Test
	void advancingRequiresTheSessionOfTheTurnCash() {
		when(turns.findAttentionById(5L))
				.thenReturn(Optional.of(Attention.restore(5L, 20L, 8L, 2L, AttentionStatusEnum.SOL)));
		when(turns.findById(20L)).thenReturn(Optional.of(paymentTurn()));
		doThrow(new DomainException(ResponseCode.NEG_004)).when(guard).requireCashierSessionOn(1L);

		assertThrows(DomainException.class, () -> service.advance(5L, AttentionStatusEnum.CUR));

		verify(turns, never()).saveAttention(any());
	}

	@Test
	void aCashierCanTakeAnUnassignedRequestedTurn() {
		Turn requested = Turn.restore(21L, new TurnCode("AC0002"), Instant.parse("2026-12-11T16:00:00Z"), null, null, 1L);
		when(guard.requireOpenCashId()).thenReturn(1L);
		when(turns.findById(21L)).thenReturn(Optional.of(requested));
		when(currentUser.require()).thenReturn(cashier());
		when(turns.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
		when(turns.findAttentionByTurn(21L))
				.thenReturn(Optional.of(Attention.restore(9L, 21L, 8L, 1L, AttentionStatusEnum.SOL)));
		when(turns.saveAttention(any())).thenAnswer(invocation -> invocation.getArgument(0));

		var response = service.take(21L);

		assertEquals("CUR", response.status());
		assertEquals(1L, response.cashId());
		assertEquals(8L, response.clientId());
	}

	private static Turn paymentTurn() {
		return Turn.restore(20L, new TurnCode("PS0007"), Instant.parse("2026-12-11T15:00:00Z"), 1L, 2L, 2L);
	}

	private static UserAccount cashier() {
		return UserAccount.restore(3L, new Username("cajero123"), new EmailAddress("cajero123@viamatica.test"),
				new HashedPassword("$2b$10$5Ze8J3m5MGs1qwLfjP5PW.PFsPxNpyFzUdFn8TgedpMcjy0KLdeaq"), RoleEnum.CAJERO,
				UserStatusEnum.ACT, Instant.parse("2026-11-02T14:00:00Z"), 1L, 1L,
				Instant.parse("2026-11-02T14:05:00Z"));
	}

	private static Client client() {
		return Client.restore(8L, "Ana", "Mora", new Identification("1712345678"), new EmailAddress("ana@viamatica.test"),
				new PhoneNumber("0991234567"), AddressLine.address("Avenida Amazonas N34-451 y Atahualpa"),
				AddressLine.reference("Frente al parque La Carolina"), ClientStatusEnum.ACT, null);
	}
}
