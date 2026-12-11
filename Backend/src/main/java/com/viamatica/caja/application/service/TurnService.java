package com.viamatica.caja.application.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.GenerateTurnRequest;
import com.viamatica.caja.application.dto.TurnAssignRequest;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.repository.TurnRepository;

@Service
public class TurnService {

	private final TurnRepository turns;
	private final CurrentUser currentUser;

	public TurnService(TurnRepository turns, CurrentUser currentUser) {
		this.turns = turns;
		this.currentUser = currentUser;
	}

	@Transactional
	public TurnResponse generate(GenerateTurnRequest request) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.GESTOR && actor.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		turns.findAttentionType(request.attentionTypeId())
				.orElseThrow(() -> new DomainException(ResponseCode.NEG_015));
		Turn turn = turns.generate(request.attentionTypeId());
		return new TurnResponse(turn.id(), turn.code().value(), turn.attentionTypeId(), null, null);
	}

	@Transactional
	public TurnResponse assign(long turnId, TurnAssignRequest request) {
		UserAccount gestor = currentUser.require();
		if (gestor.role() != RoleEnum.GESTOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		Turn current = turns.findById(turnId).orElseThrow(() -> new EntityNotFoundException("Turno", turnId));
		Turn saved = turns.save(current.assign(request.cashId(), gestor.id()));
		return new TurnResponse(saved.id(), saved.code().value(), saved.attentionTypeId(), null, null);
	}

	@Transactional(readOnly = true)
	public List<TurnResponse> findAll() {
		return turns.findAll().stream().map(turn -> new TurnResponse(turn.id(), turn.code().value(),
				turn.attentionTypeId(), null, null)).toList();
	}

	@Transactional(readOnly = true)
	public List<TurnResponse> findByClient(long clientId) {
		return turns.findAttentionsByClient(clientId).stream().map(this::toResponse).toList();
	}

	@Transactional
	public TurnResponse advance(long attentionId, AttentionStatusEnum status) {
		Attention current = turns.findAttentionById(attentionId)
				.orElseThrow(() -> new EntityNotFoundException("Atención", attentionId));
		return toResponse(turns.saveAttention(current.advance(status)));
	}

	public List<Turn> attendedSince(Instant from) {
		return turns.findAll().stream().filter(turn -> !turn.occurredAt().isBefore(from)).toList();
	}

	public long countToday() {
		Instant start = Instant.now().truncatedTo(ChronoUnit.DAYS);
		return attendedSince(start).size();
	}

	private TurnResponse toResponse(Attention attention) {
		Turn turn = turns.findById(attention.turnId()).orElseThrow(() -> new EntityNotFoundException("Turno", attention.turnId()));
		return new TurnResponse(turn.id(), turn.code().value(), attention.attentionTypeId(), attention.status().code(),
				attention.id());
	}
}
