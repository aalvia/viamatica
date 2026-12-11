package com.viamatica.caja.infrastructure.persistence.entity;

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
@Table(name = "client")
@SQLDelete(sql = "UPDATE client SET status = 'INA' WHERE clientid = ?")
@SQLRestriction("status = 'ACT'")
@Getter
@Setter
@NoArgsConstructor
public class ClientJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "clientid")
	private Long id;

	@Column(name = "name", nullable = false, length = 80)
	private String name;

	@Column(name = "lastname", nullable = false, length = 80)
	private String lastName;

	@Column(name = "identification", nullable = false, length = 13)
	private String identification;

	@Column(name = "email", nullable = false, length = 120)
	private String email;

	@Column(name = "phonenumber", nullable = false, length = 20)
	private String phoneNumber;

	@Column(name = "address", nullable = false, length = 100)
	private String address;

	@Column(name = "referenceaddress", nullable = false, length = 100)
	private String referenceAddress;

	@Column(name = "status", nullable = false, length = 3)
	private String status = "ACT";

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_userid")
	private UserJpa user;
}
