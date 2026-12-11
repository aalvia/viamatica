package com.viamatica.caja.infrastructure.persistence.jpa;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.viamatica.caja.infrastructure.persistence.entity.UserSessionJpa;

public interface UserSessionJpaRepository extends JpaRepository<UserSessionJpa, Long> {

	Optional<UserSessionJpa> findByUser_IdAndActiveTrue(Long userId);

	long countByActiveTrue();

	@Query(value = """
			select * from user_session
			where login_at >= :from and login_at < :to
			order by login_at
			""", nativeQuery = true)
	List<UserSessionJpa> findLoggedBetween(@Param("from") Instant from, @Param("to") Instant to);
}
