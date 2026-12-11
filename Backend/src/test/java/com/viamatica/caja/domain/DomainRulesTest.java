package com.viamatica.caja.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ContractStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.PlainPassword;
import com.viamatica.caja.domain.model.vo.TurnCode;
import com.viamatica.caja.domain.model.vo.Username;

class DomainRulesTest {

	@Test
	void acceptsValidUsernamePasswordAndTurnCode() {
		assertEquals("admin123", new Username("admin123").value());
		assertEquals("Admin1234", new PlainPassword("Admin1234").value());
		assertEquals("PS", new TurnCode("PS0001").prefix());
	}

	@Test
	void rejectsWeakPassword() {
		DomainException exception = assertThrows(DomainException.class, () -> new PlainPassword("admin1234"));
		assertEquals(ResponseCode.VAL_003, exception.responseCode());
	}

	@Test
	void serviceChangeRequiresVigenteContract() {
		ServiceContract renewed = ServiceContract.restore(1L, Instant.parse("2026-01-15T13:00:00Z"),
				Instant.parse("2027-01-14T23:00:00Z"), 1L, ContractStatusEnum.REN, 8L, 1L);
		DomainException exception = assertThrows(DomainException.class, renewed::assertCanChangeService);
		assertEquals(ResponseCode.NEG_006, exception.responseCode());
	}

	@Test
	void attentionMovesFromRequestedToInProgressAndThenToFinished() {
		Attention requested = Attention.restore(1L, 1L, 8L, 1L, AttentionStatusEnum.SOL);
		Attention finished = requested.advance(AttentionStatusEnum.CUR).advance(AttentionStatusEnum.FIN);
		assertEquals(AttentionStatusEnum.FIN, finished.status());
		DomainException skipped = assertThrows(DomainException.class, () -> requested.advance(AttentionStatusEnum.FIN));
		assertEquals(ResponseCode.NEG_019, skipped.responseCode());
		assertThrows(DomainException.class, () -> finished.advance(AttentionStatusEnum.CUR));
	}

	@Test
	void openingACashSessionRequiresAnInactiveSession() {
		CashAssignment assignment = CashAssignment.assign(3L, 1L).openSession(Instant.parse("2026-12-11T02:00:00Z"));
		assertEquals(true, assignment.sessionActive());
		assertThrows(DomainException.class, () -> assignment.openSession(Instant.parse("2026-12-11T03:00:00Z")));
	}
}
