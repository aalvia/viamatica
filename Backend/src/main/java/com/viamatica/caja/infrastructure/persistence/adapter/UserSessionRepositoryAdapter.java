package com.viamatica.caja.infrastructure.persistence.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.UserSession;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.repository.UserSessionRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.UserSessionJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.UserJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserSessionJpaRepository;

@Repository
@Transactional(readOnly = true)
public class UserSessionRepositoryAdapter implements UserSessionRepository {

	private final UserSessionJpaRepository sessions;
	private final UserJpaRepository users;
	private final TraceLogger traceLogger;

	public UserSessionRepositoryAdapter(UserSessionJpaRepository sessions, UserJpaRepository users,
			TraceLogger traceLogger) {
		this.sessions = sessions;
		this.users = users;
		this.traceLogger = traceLogger;
	}

	@Override
	public Optional<UserSession> findActiveByUser(long userId) {
		return sessions.findByUser_IdAndActiveTrue(userId).map(this::toDomain);
	}

	@Override
	public List<UserSession> findByLoginBetween(Instant from, Instant to) {
		return sessions.findLoggedBetween(from, to).stream().map(this::toDomain).toList();
	}

	@Override
	public long countActive() {
		return sessions.countByActiveTrue();
	}

	@Override
	@Transactional
	public UserSession open(UserSession session) {
		if (sessions.findByUser_IdAndActiveTrue(session.userId()).isPresent()) {
			throw new DomainException(ResponseCode.NEG_013);
		}
		UserSessionJpa entity = new UserSessionJpa();
		entity.setUser(users.getReferenceById(session.userId()));
		entity.setLoginAt(session.loginAt());
		entity.setLogoutAt(null);
		entity.setActive(true);
		try {
			UserSessionJpa saved = sessions.saveAndFlush(entity);
			traceLogger.stateChange("user_session", saved.getId(), "inactive", "active");
			return toDomain(saved);
		} catch (DataAccessException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	@Transactional
	public UserSession close(long sessionId, Instant when) {
		UserSessionJpa entity = sessions.findById(sessionId)
				.orElseThrow(() -> new EntityNotFoundException("Sesión", sessionId));
		UserSession closed = toDomain(entity).close(when);
		entity.setLogoutAt(closed.logoutAt());
		entity.setActive(false);
		UserSessionJpa saved = sessions.saveAndFlush(entity);
		traceLogger.stateChange("user_session", saved.getId(), "active", "inactive");
		return toDomain(saved);
	}

	private UserSession toDomain(UserSessionJpa entity) {
		return UserSession.restore(entity.getId(), entity.getUser().getId(), entity.getLoginAt(), entity.getLogoutAt(),
				entity.isActive());
	}
}
