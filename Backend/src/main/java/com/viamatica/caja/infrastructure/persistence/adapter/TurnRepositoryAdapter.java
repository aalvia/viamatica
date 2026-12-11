package com.viamatica.caja.infrastructure.persistence.adapter;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.AttentionType;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.vo.TurnCode;
import com.viamatica.caja.domain.repository.TurnRepository;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.infrastructure.persistence.PersistenceExceptions;
import com.viamatica.caja.infrastructure.persistence.entity.AttentionJpa;
import com.viamatica.caja.infrastructure.persistence.entity.TurnJpa;
import com.viamatica.caja.infrastructure.persistence.jpa.AttentionJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.AttentionStatusJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.AttentionTypeJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.CashJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.ClientJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.TurnJpaRepository;
import com.viamatica.caja.infrastructure.persistence.jpa.UserJpaRepository;

import jakarta.persistence.EntityManager;

@Repository
@Transactional(readOnly = true)
public class TurnRepositoryAdapter implements TurnRepository {

	private final TurnJpaRepository turns;
	private final AttentionTypeJpaRepository types;
	private final AttentionJpaRepository attentions;
	private final AttentionStatusJpaRepository attentionStatuses;
	private final ClientJpaRepository clients;
	private final CashJpaRepository cashes;
	private final UserJpaRepository users;
	private final EntityManager entityManager;
	private final TraceLogger traceLogger;

	public TurnRepositoryAdapter(TurnJpaRepository turns, AttentionTypeJpaRepository types,
			AttentionJpaRepository attentions, AttentionStatusJpaRepository attentionStatuses,
			ClientJpaRepository clients, CashJpaRepository cashes, UserJpaRepository users,
			EntityManager entityManager, TraceLogger traceLogger) {
		this.turns = turns;
		this.types = types;
		this.attentions = attentions;
		this.attentionStatuses = attentionStatuses;
		this.clients = clients;
		this.cashes = cashes;
		this.users = users;
		this.entityManager = entityManager;
		this.traceLogger = traceLogger;
	}

	@Override
	@Transactional
	public Turn generate(long attentionTypeId) {
		try {
			Object row = entityManager.createNativeQuery("""
					SELECT turnid, description, date, cash_cashid, usergestorid, attentiontype_attentiontypeid
					FROM fn_generar_codigo_turno(:attentionTypeId)
					""").setParameter("attentionTypeId", attentionTypeId).getSingleResult();
			Object[] columns = row instanceof Object[] values ? values : new Object[] { row };
			Turn turn = Turn.restore(asLong(columns[0]), new TurnCode(asText(columns[1])), asInstant(columns[2]),
					asLong(columns[3]), asLong(columns[4]), asLong(columns[5]));
			traceLogger.stateChange("turn", turn.id(), null, turn.code().value());
			return turn;
		} catch (com.viamatica.caja.domain.exception.DomainException exception) {
			throw exception;
		} catch (RuntimeException exception) {
			throw PersistenceExceptions.translate(exception);
		}
	}

	@Override
	public Optional<Turn> findById(long id) {
		return turns.findById(id).map(this::toDomain);
	}

	@Override
	public List<Turn> findAll() {
		return turns.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Transactional
	public Turn save(Turn turn) {
		TurnJpa entity = turn.id() == null ? new TurnJpa()
				: turns.findById(turn.id()).orElseThrow(() -> new EntityNotFoundException("Turno", turn.id()));
		entity.setDescription(turn.code().value());
		entity.setOccurredAt(turn.occurredAt());
		entity.setCash(turn.cashId() == null ? null : cashes.getReferenceById(turn.cashId()));
		entity.setGestor(turn.gestorId() == null ? null : users.getReferenceById(turn.gestorId()));
		entity.setAttentionType(types.getReferenceById(turn.attentionTypeId()));
		return toDomain(turns.saveAndFlush(entity));
	}

	@Override
	public List<AttentionType> findAttentionTypes() {
		return types.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	public Optional<AttentionType> findAttentionType(long id) {
		return types.findById(id).map(this::toDomain);
	}

	@Override
	@Transactional
	public Attention saveAttention(Attention attention) {
		AttentionJpa entity = attention.id() == null ? new AttentionJpa()
				: attentions.findById(attention.id())
						.orElseThrow(() -> new EntityNotFoundException("Atención", attention.id()));
		String previous = entity.getStatus() == null ? null : entity.getStatus().getId();
		entity.setTurn(turns.getReferenceById(attention.turnId()));
		entity.setClient(clients.getReferenceById(attention.clientId()));
		entity.setAttentionType(types.getReferenceById(attention.attentionTypeId()));
		entity.setStatus(attentionStatuses.findById(attention.status().code())
				.orElseThrow(() -> new EntityNotFoundException("Estado de atención", attention.status())));
		AttentionJpa saved = attentions.saveAndFlush(entity);
		if (previous != null && !previous.equals(saved.getStatus().getId())) {
			traceLogger.stateChange("attention", saved.getId(), previous, saved.getStatus().getId());
		}
		return toDomain(saved);
	}

	@Override
	public java.util.Optional<Attention> findAttentionById(long id) {
		return attentions.findById(id).map(this::toDomain);
	}

	@Override
	public Optional<Attention> findAttentionByTurn(long turnId) {
		return attentions.findByTurn_Id(turnId).map(this::toDomain);
	}

	@Override
	public List<Attention> findAttentions() {
		return attentions.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	public List<Attention> findAttentionsByClient(long clientId) {
		return attentions.findByClient_Id(clientId).stream().map(this::toDomain).toList();
	}

	private Turn toDomain(TurnJpa entity) {
		return Turn.restore(entity.getId(), new TurnCode(entity.getDescription().trim()), entity.getOccurredAt(),
				entity.getCash() == null ? null : entity.getCash().getId(),
				entity.getGestor() == null ? null : entity.getGestor().getId(), entity.getAttentionType().getId());
	}

	private AttentionType toDomain(com.viamatica.caja.infrastructure.persistence.entity.AttentionTypeJpa entity) {
		return AttentionType.restore(entity.getId(), entity.getPrefix().trim(), entity.getDescription());
	}

	private Attention toDomain(AttentionJpa entity) {
		return Attention.restore(entity.getId(), entity.getTurn().getId(), entity.getClient().getId(),
				entity.getAttentionType().getId(), AttentionStatusEnum.fromCode(entity.getStatus().getId()));
	}

	private static Long asLong(Object value) {
		if (value == null) {
			return null;
		}
		return ((Number) value).longValue();
	}

	private static String asText(Object value) {
		return value.toString().trim();
	}

	private static Instant asInstant(Object value) {
		if (value instanceof Timestamp timestamp) {
			return timestamp.toInstant();
		}
		if (value instanceof OffsetDateTime offsetDateTime) {
			return offsetDateTime.toInstant();
		}
		if (value instanceof Instant instant) {
			return instant;
		}
		throw new IllegalStateException("Fecha de turno no reconocida: " + value);
	}
}
