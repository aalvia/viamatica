package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.viamatica.caja.infrastructure.persistence.entity.ClientJpa;

public interface ClientJpaRepository extends JpaRepository<ClientJpa, Long> {

	@Query(value = "select * from client where clientid = :id", nativeQuery = true)
	Optional<ClientJpa> findAnyById(@Param("id") Long id);

	Optional<ClientJpa> findByIdentification(String identification);

	Optional<ClientJpa> findByUser_Id(Long userId);
}
