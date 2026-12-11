package com.viamatica.caja.infrastructure.persistence.entity;

import java.time.Instant;

import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usercash")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class UserCashJpa {

	@EmbeddedId
	private UserCashId id;

	@MapsId("userId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_userid", nullable = false)
	private UserJpa user;

	@MapsId("cashId")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cash_cashid", nullable = false)
	private CashJpa cash;

	@Column(name = "active", nullable = false)
	private boolean active = true;

	@Column(name = "session_active", nullable = false)
	private boolean sessionActive;

	@Column(name = "session_started_at")
	private Instant sessionStartedAt;
}
