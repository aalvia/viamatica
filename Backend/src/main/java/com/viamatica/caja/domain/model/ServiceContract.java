package com.viamatica.caja.domain.model;

import java.time.Instant;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ContractStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;

public final class ServiceContract {

	private final Long id;
	private final Instant startAt;
	private final Instant endAt;
	private final long serviceId;
	private final ContractStatusEnum status;
	private final long clientId;
	private final long paymentMethodId;

	private ServiceContract(Long id, Instant startAt, Instant endAt, long serviceId, ContractStatusEnum status,
			long clientId, long paymentMethodId) {
		if (startAt == null) {
			throw new DomainException(ResponseCode.VAL_001, "El contrato requiere fecha de inicio");
		}
		if (endAt != null && endAt.isBefore(startAt)) {
			throw new DomainException(ResponseCode.VAL_001, "La fecha fin no puede ser anterior al inicio");
		}
		this.id = id;
		this.startAt = startAt;
		this.endAt = endAt;
		this.serviceId = serviceId;
		this.status = status;
		this.clientId = clientId;
		this.paymentMethodId = paymentMethodId;
	}

	public static ServiceContract restore(Long id, Instant startAt, Instant endAt, long serviceId,
			ContractStatusEnum status, long clientId, long paymentMethodId) {
		return new ServiceContract(id, startAt, endAt, serviceId, status, clientId, paymentMethodId);
	}

	public void assertCanChangeService() {
		if (status != ContractStatusEnum.VIG) {
			throw new DomainException(ResponseCode.NEG_006);
		}
	}

	public ServiceContract cancel(Instant end) {
		if (!status.isOperable()) {
			throw new DomainException(ResponseCode.NEG_006, "Solo se cancela un contrato vigente o renovado");
		}
		return new ServiceContract(id, startAt, end, serviceId, ContractStatusEnum.CAN, clientId, paymentMethodId);
	}

	public ServiceContract changePaymentMethod(long newPaymentMethodId) {
		if (!status.isOperable()) {
			throw new DomainException(ResponseCode.NEG_006, "Solo se cambia el pago de un contrato vigente o renovado");
		}
		return new ServiceContract(id, startAt, endAt, serviceId, status, clientId, newPaymentMethodId);
	}

	public Long id() {
		return id;
	}

	public Instant startAt() {
		return startAt;
	}

	public Instant endAt() {
		return endAt;
	}

	public long serviceId() {
		return serviceId;
	}

	public ContractStatusEnum status() {
		return status;
	}

	public long clientId() {
		return clientId;
	}

	public long paymentMethodId() {
		return paymentMethodId;
	}
}
