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
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;
import com.viamatica.caja.domain.model.vo.TurnCode;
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

	private static Turn paymentTurn() {
		return Turn.restore(20L, new TurnCode("PS0007"), Instant.parse("2026-12-11T15:00:00Z"), 1L, 2L, 2L);
	}

	private static Client client() {
		return Client.restore(8L, "Ana", "Mora", new Identification("1712345678"), new EmailAddress("ana@viamatica.test"),
				new PhoneNumber("0991234567"), AddressLine.address("Avenida Amazonas N34-451 y Atahualpa"),
				AddressLine.reference("Frente al parque La Carolina"), ClientStatusEnum.ACT, null);
	}
}
