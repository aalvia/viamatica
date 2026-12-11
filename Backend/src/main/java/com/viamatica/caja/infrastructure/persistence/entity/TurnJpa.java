package com.viamatica.caja.infrastructure.persistence.entity;

import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "turn")
@Getter
@Setter
@NoArgsConstructor
public class TurnJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "turnid")
	private Long id;

	@Column(name = "description", nullable = false, length = 6)
	@JdbcTypeCode(SqlTypes.CHAR)
	private String description;

	@Column(name = "date", nullable = false)
	private Instant occurredAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "cash_cashid")
	private CashJpa cash;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "usergestorid")
	private UserJpa gestor;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "attentiontype_attentiontypeid", nullable = false)
	private AttentionTypeJpa attentionType;
}
