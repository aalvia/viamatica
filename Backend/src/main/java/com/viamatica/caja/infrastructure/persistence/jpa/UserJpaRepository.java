package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.viamatica.caja.infrastructure.persistence.entity.UserJpa;

public interface UserJpaRepository extends JpaRepository<UserJpa, Long> {

	@Query(value = "select * from \"user\" where userid = :id", nativeQuery = true)
	Optional<UserJpa> findAnyById(@Param("id") Long id);

	@Query(value = "select * from \"user\" order by userid", nativeQuery = true)
	List<UserJpa> findAny();

	Optional<UserJpa> findByUsername(String username);

	boolean existsByUsername(String username);

	List<UserJpa> findByCreatedBy_IdAndStatus_Id(Long createdById, String statusId);
}
