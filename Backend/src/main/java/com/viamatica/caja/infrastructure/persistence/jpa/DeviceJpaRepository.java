package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.DeviceJpa;

public interface DeviceJpaRepository extends JpaRepository<DeviceJpa, Long> {

	List<DeviceJpa> findByService_Id(Long serviceId);
}
