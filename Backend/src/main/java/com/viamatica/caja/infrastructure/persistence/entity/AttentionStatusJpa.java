package com.viamatica.caja.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "attentionstatus")
@Getter
@Setter
@NoArgsConstructor
public class AttentionStatusJpa {

	@Id
	@Column(name = "statusid", length = 3)
	private String id;

	@Column(name = "description", nullable = false, length = 80)
	private String description;
}
