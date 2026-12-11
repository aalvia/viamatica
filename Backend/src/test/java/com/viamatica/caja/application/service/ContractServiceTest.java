package com.viamatica.caja.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

import com.viamatica.caja.application.dto.ChangeServiceRequest;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.ServiceContract;
import com.viamatica.caja.domain.model.enums.ContractStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.repository.ContractRepository;
import com.viamatica.caja.domain.repository.PaymentMethodRepository;
import com.viamatica.caja.domain.repository.ServiceRepository;

@ExtendWith(MockitoExtension.class)
class ContractServiceTest {

	private static final Instant START = Instant.parse("2026-01-15T13:00:00Z");
	private static final Instant END = Instant.parse("2027-01-14T23:00:00Z");

	@Mock
	private ContractRepository contracts;
	@Mock
	private ServiceRepository services;
	@Mock
	private PaymentMethodRepository paymentMethods;
	@Mock
	private OperationGuard guard;
	@InjectMocks
	private ContractService service;

	@Test
	void renewsTheContractAndKeepsTheOriginalEndDate() {
		when(contracts.findById(10L)).thenReturn(Optional.of(contract(10L, ContractStatusEnum.VIG, 1L)));
		when(contracts.changeService(10L, 3L))
				.thenReturn(contract(11L, ContractStatusEnum.REN, 3L));

		var response = service.changeService(10L, new ChangeServiceRequest(3L));

		assertEquals(END, response.endAt());
		assertEquals("REN", response.status());
		verify(contracts).changeService(10L, 3L);
	}

	@Test
	void rejectsTheChangeWhenTheRenewedContractDoesNotKeepTheEndDate() {
		when(contracts.findById(10L)).thenReturn(Optional.of(contract(10L, ContractStatusEnum.VIG, 1L)));
		when(contracts.changeService(10L, 3L)).thenReturn(ServiceContract.restore(11L, Instant.now(),
				Instant.parse("2028-01-01T00:00:00Z"), 3L, ContractStatusEnum.REN, 8L, 1L));

		DomainException exception = assertThrows(DomainException.class,
				() -> service.changeService(10L, new ChangeServiceRequest(3L)));

		assertEquals(ResponseCode.NEG_006, exception.responseCode());
	}

	@Test
	void doesNotCallTheStoredProcedureWhenTheContractIsNotVigente() {
		when(contracts.findById(10L)).thenReturn(Optional.of(contract(10L, ContractStatusEnum.REN, 1L)));

		DomainException exception = assertThrows(DomainException.class,
				() -> service.changeService(10L, new ChangeServiceRequest(3L)));

		assertEquals(ResponseCode.NEG_006, exception.responseCode());
		verify(contracts, never()).changeService(10L, 3L);
	}

	private static ServiceContract contract(long id, ContractStatusEnum status, long serviceId) {
		return ServiceContract.restore(id, START, END, serviceId, status, 8L, 1L);
	}
}
