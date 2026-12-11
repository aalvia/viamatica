package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.InternetService;
import com.viamatica.caja.domain.model.ServiceDevice;
import com.viamatica.caja.domain.model.vo.Money;
import com.viamatica.caja.domain.repository.ServiceRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.entity.DeviceJpa;
import com.viamatica.caja.infrastructure.persistence.entity.ServiceJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.DeviceJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ServiceJpaRepository;

@Repository
@Transactional(readOnly = true)
public class ServiceRepositoryAdapter implements ServiceRepository {

	private final ServiceJpaRepository services;
	private final DeviceJpaRepository devices;
	private final TraceLogger traceLogger;

	public ServiceRepositoryAdapter(ServiceJpaRepository services, DeviceJpaRepository devices,
			TraceLogger traceLogger) {
		this.services = services;
		this.devices = devices;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<InternetService> findById(long id) {
		return services.findById(id).map(this::toDomain);
	}

	@Override
	public List<InternetService> findAll() {
		return services.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public InternetService save(InternetService service) {
		ServiceJpa entity = service.id() == null ? new ServiceJpa()
				: services.findById(service.id())
						.orElseThrow(() -> new EntityNotFoundException("Servicio", service.id()));
		boolean previous = entity.isActive();
		entity.setName(service.name());
		entity.setDescription(service.description());
		entity.setSpeedMbps(service.speedMbps());
		entity.setPrice(service.price().amount());
		entity.setActive(service.active());
		ServiceJpa saved = services.saveAndFlush(entity);
		if (service.id() != null && previous != saved.isActive()) {
			traceLogger.stateChange("service", saved.getId(), String.valueOf(previous), String.valueOf(saved.isActive()));
		}
		return toDomain(saved);
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		InternetService current = findById(id).orElseThrow(() -> new EntityNotFoundException("Servicio", id));
		save(current.deactivate());
	}

	@Override
	public List<ServiceDevice> findDevices(long serviceId) {
		return devices.findByService_Id(serviceId).stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public ServiceDevice saveDevice(ServiceDevice device) {
		DeviceJpa entity = device.id() == null ? new DeviceJpa()
				: devices.findById(device.id()).orElseThrow(() -> new EntityNotFoundException("Equipo", device.id()));
		entity.setName(device.name());
		entity.setService(services.getReferenceById(device.serviceId()));
		entity.setActive(device.active());
		return toDomain(devices.saveAndFlush(entity));
	}

	@Override
	@Transactional
	public void deactivateDevice(long id) {
		ServiceDevice current = devices.findById(id).map(this::toDomain)
				.orElseThrow(() -> new EntityNotFoundException("Equipo", id));
		saveDevice(current.deactivate());
		traceLogger.stateChange("device", id, "active", "inactive");
	}

	private InternetService toDomain(ServiceJpa entity) {
		return InternetService.restore(entity.getId(), entity.getName(), entity.getDescription(), entity.getSpeedMbps(),
				new Money(entity.getPrice()), entity.isActive());
	}

	private ServiceDevice toDomain(DeviceJpa entity) {
		return ServiceDevice.restore(entity.getId(), entity.getName(), entity.getService().getId(), entity.isActive());
	}
}
