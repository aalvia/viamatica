package com.viamatica.caja.infrastructure.persistence.entity;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "attentiontype")
@Getter
@Setter
@NoArgsConstructor
public class AttentionTypeJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "attentiontypeid")
	private Long id;

	@Column(name = "prefix", nullable = false, length = 2)
	@JdbcTypeCode(SqlTypes.CHAR)
	private String prefix;

	@Column(name = "description", nullable = false, length = 80)
	private String description;
}
