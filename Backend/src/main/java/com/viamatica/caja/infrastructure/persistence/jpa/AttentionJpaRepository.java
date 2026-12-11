package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.viamatica.caja.infrastructure.persistence.entity.AttentionJpa;

public interface AttentionJpaRepository extends JpaRepository<AttentionJpa, Long> {

	List<AttentionJpa> findByClient_Id(Long clientId);

	Optional<AttentionJpa> findByTurn_Id(Long turnId);
}
