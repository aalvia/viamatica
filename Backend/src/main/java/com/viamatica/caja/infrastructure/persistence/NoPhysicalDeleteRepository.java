package com.viamatica.caja.infrastructure.persistence;

import org.hibernate.annotations.SQLDelete;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;

import jakarta.persistence.EntityManager;

public class NoPhysicalDeleteRepository<T, ID> extends SimpleJpaRepository<T, ID> {

	public NoPhysicalDeleteRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
		super(entityInformation, entityManager);
	}

	@Override
	public void delete(T entity) {
		if (entity.getClass().isAnnotationPresent(SQLDelete.class)) {
			super.delete(entity);
			return;
		}
		throw new DomainException(ResponseCode.NEG_014);
	}

	@Override
	public void deleteAllInBatch() {
		throw new DomainException(ResponseCode.NEG_014);
	}

	@Override
	public void deleteAllInBatch(Iterable<T> entities) {
		throw new DomainException(ResponseCode.NEG_014);
	}

	@Override
	public void deleteAllByIdInBatch(Iterable<ID> ids) {
		throw new DomainException(ResponseCode.NEG_014);
	}
}
