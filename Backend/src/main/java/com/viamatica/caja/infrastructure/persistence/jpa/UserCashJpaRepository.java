package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.viamatica.caja.infrastructure.persistence.entity.UserCashId;
import com.viamatica.caja.infrastructure.persistence.entity.UserCashJpa;

public interface UserCashJpaRepository extends JpaRepository<UserCashJpa, UserCashId> {

	@Query(value = "select * from usercash where user_userid = :userId and cash_cashid = :cashId", nativeQuery = true)
	Optional<UserCashJpa> findAny(@Param("userId") Long userId, @Param("cashId") Long cashId);

	Optional<UserCashJpa> findById_UserIdAndId_CashId(Long userId, Long cashId);

	List<UserCashJpa> findById_CashId(Long cashId);
}
