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
@Table(name = "contract")
@SQLDelete(sql = "UPDATE contract SET statuscontract_statusid = 'CAN', enddate = CURRENT_TIMESTAMP WHERE contractid = ?")
@SQLRestriction("statuscontract_statusid IN ('VIG', 'REN')")
@Getter
@Setter
@NoArgsConstructor
public class ContractJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "contractid")
	private Long id;

	@Column(name = "startdate", nullable = false)
	private Instant startAt;

	@Column(name = "enddate")
	private Instant endAt;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "service_serviceid", nullable = false)
	private ServiceJpa service;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "statuscontract_statusid", nullable = false)
	private ContractStatusJpa status;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "client_clientid", nullable = false)
	private ClientJpa client;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "methodpayment_methodpaymentid", nullable = false)
	private PaymentMethodJpa paymentMethod;
}
