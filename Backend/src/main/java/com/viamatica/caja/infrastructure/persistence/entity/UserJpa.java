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
@Table(name = "\"user\"")
@SQLDelete(sql = "UPDATE \"user\" SET userstatus_statusid = 'INA' WHERE userid = ?")
@SQLRestriction("userstatus_statusid <> 'INA'")
@Getter
@Setter
@NoArgsConstructor
public class UserJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "userid")
	private Long id;

	@Column(name = "username", nullable = false, length = 20)
	private String username;

	@Column(name = "email", nullable = false, length = 120)
	private String email;

	@Column(name = "password", nullable = false, length = 100)
	private String password;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "rol_rolid", nullable = false)
	private RoleJpa role;

	@Column(name = "creationdate", nullable = false)
	private Instant createdAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "usercreate")
	private UserJpa createdBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "userapproval")
	private UserJpa approvedBy;

	@Column(name = "dateapproval")
	private Instant approvedAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "userstatus_statusid", nullable = false)
	private UserStatusJpa status;
}
