package com.viamatica.caja.infrastructure.persistence.jpa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.viamatica.caja.infrastructure.persistence.entity.MenuJpa;

public interface MenuJpaRepository extends JpaRepository<MenuJpa, Integer> {

	@Query("""
			select m from MenuJpa m, RolMenuJpa rm, RoleJpa r
			where rm.id.menuId = m.id and rm.id.roleId = r.id and r.name = :role
			order by m.displayOrder
			""")
	List<MenuJpa> findByRoleName(@Param("role") String role);
}
