package com.viamatica.caja.infrastructure.persistence.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "rol_menu")
@Getter
@Setter
@NoArgsConstructor
public class RolMenuJpa {

	@EmbeddedId
	private RolMenuId id;
}
