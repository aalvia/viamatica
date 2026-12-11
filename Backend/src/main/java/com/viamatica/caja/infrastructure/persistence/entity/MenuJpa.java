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
@Table(name = "menu")
@SQLDelete(sql = "UPDATE menu SET active = false WHERE menuid = ?")
@SQLRestriction("active = true")
@Getter
@Setter
@NoArgsConstructor
public class MenuJpa {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "menuid")
	private Integer id;

	@Column(name = "label", nullable = false, length = 80)
	private String label;

	@Column(name = "route", nullable = false, length = 120)
	private String route;

	@Column(name = "icon", nullable = false, length = 40)
	private String icon;

	@Column(name = "display_order", nullable = false)
	private int displayOrder;

	@Column(name = "active", nullable = false)
	private boolean active = true;
}
