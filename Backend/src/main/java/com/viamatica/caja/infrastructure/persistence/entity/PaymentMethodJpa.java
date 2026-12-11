package com.viamatica.caja.infrastructure.persistence.entity;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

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
@Table(name = "methodpayment")
@SQLDelete(sql = "UPDATE methodpayment SET active = false WHERE methodpaymentid = ?")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class PaymentMethodJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "methodpaymentid")
	private Long id;

	@Column(name = "description", nullable = false, length = 80)
	private String description;

	@Column(name = "active", nullable = false)
	private boolean active = true;
}
