package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.RoleJpa;

public interface RoleJpaRepository extends JpaRepository<RoleJpa, Integer> {

	Optional<RoleJpa> findByName(String name);
}
