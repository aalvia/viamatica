package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.ServiceJpa;

public interface ServiceJpaRepository extends JpaRepository<ServiceJpa, Long> {
}
