package com.viamatica.caja.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.UserStatusJpa;

public interface UserStatusJpaRepository extends JpaRepository<UserStatusJpa, String> {
}
