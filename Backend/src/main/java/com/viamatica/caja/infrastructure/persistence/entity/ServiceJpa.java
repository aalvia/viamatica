package com.viamatica.caja.infrastructure.persistence.entity;

import java.math.BigDecimal;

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
@Table(name = "service")
@SQLDelete(sql = "UPDATE service SET active = false WHERE serviceid = ?")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class ServiceJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "serviceid")
	private Long id;

	@Column(name = "servicename", nullable = false, length = 80)
	private String name;

	@Column(name = "servicedescription", nullable = false, length = 200)
	private String description;

	@Column(name = "speed_mbps", nullable = false)
	private int speedMbps;

	@Column(name = "price", nullable = false, precision = 12, scale = 2)
	private BigDecimal price;

	@Column(name = "active", nullable = false)
	private boolean active = true;
}
