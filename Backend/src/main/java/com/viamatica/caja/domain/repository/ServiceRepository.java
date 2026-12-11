package com.viamatica.caja.domain.repository;

import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.InternetService;
import com.viamatica.caja.domain.model.ServiceDevice;

public interface ServiceRepository {

	Optional<InternetService> findById(long id);

	List<InternetService> findAll();

	InternetService save(InternetService service);

	void deactivate(long id);

	List<ServiceDevice> findDevices(long serviceId);

	ServiceDevice saveDevice(ServiceDevice device);

	void deactivateDevice(long id);
}
