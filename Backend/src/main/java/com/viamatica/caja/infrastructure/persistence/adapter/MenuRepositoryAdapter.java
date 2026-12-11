package com.viamatica.caja.infrastructure.persistence.adapter;

import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.MenuOption;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.repository.MenuRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.entity.MenuJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.MenuJpaRepository;

@Repository
@Transactional(readOnly = true)
public class MenuRepositoryAdapter implements MenuRepository {

	private final MenuJpaRepository menus;
	private final TraceLogger traceLogger;

	public MenuRepositoryAdapter(MenuJpaRepository menus, TraceLogger traceLogger) {
		this.menus = menus;
		this.traceLogger = traceLogger;
	}

	@Override
	public List<MenuOption> findByRole(RoleEnum role) {
		return menus.findByRoleName(role.name()).stream().map(this::toDomain).toList();
	}

	@Override
	public List<MenuOption> findAll() {
		return menus.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public MenuOption save(MenuOption menuOption) {
		MenuJpa entity = menuOption.id() == null ? new MenuJpa()
				: menus.findById(menuOption.id().intValue())
						.orElseThrow(() -> new EntityNotFoundException("Menú", menuOption.id()));
		boolean previous = entity.isActive();
		entity.setLabel(menuOption.label());
		entity.setRoute(menuOption.route());
		entity.setIcon(menuOption.icon());
		entity.setDisplayOrder(menuOption.displayOrder());
		entity.setActive(menuOption.active());
		MenuJpa saved = menus.saveAndFlush(entity);
		if (menuOption.id() != null && previous != saved.isActive()) {
			traceLogger.stateChange("menu", saved.getId(), String.valueOf(previous), String.valueOf(saved.isActive()));
		}
		return toDomain(saved);
	}

	@Override
	@Transactional
	public void deactivate(long id) {
		MenuOption current = menus.findById((int) id).map(this::toDomain)
				.orElseThrow(() -> new EntityNotFoundException("Menú", id));
		save(current.deactivate());
	}

	private MenuOption toDomain(MenuJpa entity) {
		return MenuOption.restore(entity.getId().longValue(), entity.getLabel(), entity.getRoute(), entity.getIcon(),
				entity.getDisplayOrder(), entity.isActive());
	}
}
