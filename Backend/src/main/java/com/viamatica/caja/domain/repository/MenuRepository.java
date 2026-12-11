package com.viamatica.caja.domain.repository;

import java.util.List;

import com.viamatica.caja.domain.model.MenuOption;
import com.viamatica.caja.domain.model.enums.RoleEnum;

public interface MenuRepository {

	List<MenuOption> findByRole(RoleEnum role);

	List<MenuOption> findAll();

	MenuOption save(MenuOption menuOption);

	void deactivate(long id);
}
