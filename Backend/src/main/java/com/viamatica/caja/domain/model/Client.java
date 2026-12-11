package com.viamatica.caja.domain.model;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;

public final class Client {

	private final Long id;
	private final String name;
	private final String lastName;
	private final Identification identification;
	private final EmailAddress email;
	private final PhoneNumber phoneNumber;
	private final AddressLine address;
	private final AddressLine reference;
	private final ClientStatusEnum status;
	private final Long userId;

	private Client(Long id, String name, String lastName, Identification identification, EmailAddress email,
			PhoneNumber phoneNumber, AddressLine address, AddressLine reference, ClientStatusEnum status,
			Long userId) {
		if (name == null || name.isBlank() || lastName == null || lastName.isBlank()) {
			throw new DomainException(ResponseCode.VAL_001, "El cliente requiere nombres y apellidos");
		}
		this.id = id;
		this.name = name;
		this.lastName = lastName;
		this.identification = identification;
		this.email = email;
		this.phoneNumber = phoneNumber;
		this.address = address;
		this.reference = reference;
		this.status = status;
		this.userId = userId;
	}

	public static Client restore(Long id, String name, String lastName, Identification identification,
			EmailAddress email, PhoneNumber phoneNumber, AddressLine address, AddressLine reference,
			ClientStatusEnum status, Long userId) {
		return new Client(id, name, lastName, identification, email, phoneNumber, address, reference, status, userId);
	}

	public Client deactivate() {
		return new Client(id, name, lastName, identification, email, phoneNumber, address, reference,
				ClientStatusEnum.INA, userId);
	}

	public Client activate() {
		return new Client(id, name, lastName, identification, email, phoneNumber, address, reference,
				ClientStatusEnum.ACT, userId);
	}

	public Client linkUser(long linkedUserId) {
		return new Client(id, name, lastName, identification, email, phoneNumber, address, reference, status,
				linkedUserId);
	}

	public Long id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String lastName() {
		return lastName;
	}

	public Identification identification() {
		return identification;
	}

	public EmailAddress email() {
		return email;
	}

	public PhoneNumber phoneNumber() {
		return phoneNumber;
	}

	public AddressLine address() {
		return address;
	}

	public AddressLine reference() {
		return reference;
	}

	public ClientStatusEnum status() {
		return status;
	}

	public Long userId() {
		return userId;
	}
}
