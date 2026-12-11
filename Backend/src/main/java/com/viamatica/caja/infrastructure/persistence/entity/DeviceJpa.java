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
@Table(name = "device")
@SQLDelete(sql = "UPDATE device SET active = false WHERE deviceid = ?")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class DeviceJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "deviceid")
	private Long id;

	@Column(name = "devicename", nullable = false, length = 80)
	private String name;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "service_serviceid", nullable = false)
	private ServiceJpa service;

	@Column(name = "active", nullable = false)
	private boolean active = true;
}
