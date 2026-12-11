package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.RolMenuId;
import com.viamatica.caja.infrastructure.persistence.entity.RolMenuJpa;

public interface RolMenuJpaRepository extends JpaRepository<RolMenuJpa, RolMenuId> {
}
