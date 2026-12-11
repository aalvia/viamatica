package com.viamatica.caja.domain.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.viamatica.caja.domain.model.UserSession;

public interface UserSessionRepository {

	Optional<UserSession> findActiveByUser(long userId);

	List<UserSession> findByLoginBetween(Instant from, Instant to);

	long countActive();

	UserSession open(UserSession session);

	UserSession close(long sessionId, Instant when);
}
