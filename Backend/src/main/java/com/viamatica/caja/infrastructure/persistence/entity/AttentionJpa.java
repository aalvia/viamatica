package com.viamatica.caja.infrastructure.persistence.entity;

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
@Table(name = "attention")
@Getter
@Setter
@NoArgsConstructor
public class AttentionJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "attentionid")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "turn_turnid", nullable = false)
	private TurnJpa turn;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "client_clientid", nullable = false)
	private ClientJpa client;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "attentiontype_attentiontypeid", nullable = false)
	private AttentionTypeJpa attentionType;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "attentionstatus_statusid", nullable = false)
	private AttentionStatusJpa status;
}
