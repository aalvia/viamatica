package com.viamatica.caja.infrastructure.persistence.entity;

import java.time.Instant;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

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
@Table(name = "user_session")
@SQLDelete(sql = "UPDATE user_session SET active = false, logout_at = CURRENT_TIMESTAMP WHERE sessionid = ? AND active = true")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class UserSessionJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "sessionid")
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_userid", nullable = false)
	private UserJpa user;

	@Column(name = "login_at", nullable = false)
	private Instant loginAt;

	@Column(name = "logout_at")
	private Instant logoutAt;

	@Column(name = "active", nullable = false)
	private boolean active = true;
}
