package com.viamatica.caja.application.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.AttendTurnRequest;
import com.viamatica.caja.application.dto.GenerateTurnRequest;
import com.viamatica.caja.application.dto.TurnAssignRequest;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.domain.repository.TurnRepository;

@Service
public class TurnService {

	private final TurnRepository turns;
	private final CashRepository cashes;
	private final ClientRepository clients;
	private final CurrentUser currentUser;
	private final OperationGuard guard;

	public TurnService(TurnRepository turns, CashRepository cashes, ClientRepository clients, CurrentUser currentUser,
			OperationGuard guard) {
		this.turns = turns;
		this.cashes = cashes;
		this.clients = clients;
		this.currentUser = currentUser;
		this.guard = guard;
	}

	@Transactional
	public TurnResponse generate(GenerateTurnRequest request) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.GESTOR && actor.role() != RoleEnum.CAJERO) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		turns.findAttentionType(request.attentionTypeId())
				.orElseThrow(() -> new DomainException(ResponseCode.NEG_015));
		return view(turns.generate(request.attentionTypeId()), null);
	}

	@Transactional
	public TurnResponse assign(long turnId, TurnAssignRequest request) {
		UserAccount gestor = currentUser.require();
		if (gestor.role() != RoleEnum.GESTOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		Turn current = requireTurn(turnId);
		cashes.findById(request.cashId()).orElseThrow(() -> new EntityNotFoundException("Caja", request.cashId()));
		Attention attention = turns.findAttentionByTurn(turnId).orElse(null);
		if (attention != null && attention.status() != AttentionStatusEnum.SOL) {
			throw new DomainException(ResponseCode.NEG_018, "El turno ya se está atendiendo y no se puede reasignar");
		}
		return view(turns.save(current.assign(request.cashId(), gestor.id())), attention);
	}

	@Transactional(readOnly = true)
	public List<TurnResponse> findAll() {
		Map<Long, Attention> byTurn = turns.findAttentions().stream()
				.collect(Collectors.toMap(Attention::turnId, Function.identity()));
		return turns.findAll().stream().sorted(Comparator.comparing(Turn::id))
				.map(turn -> view(turn, byTurn.get(turn.id()))).toList();
	}

	@Transactional(readOnly = true)
	public TurnResponse findById(long turnId) {
		return view(requireTurn(turnId), turns.findAttentionByTurn(turnId).orElse(null));
	}

	@Transactional(readOnly = true)
	public List<TurnResponse> findByClient(long clientId) {
		UserAccount actor = currentUser.require();
		if (actor.role() == RoleEnum.CLIENTE) {
			Client own = clients.findByUserId(actor.id())
					.orElseThrow(() -> new EntityNotFoundException("Cliente", actor.id()));
			if (!own.id().equals(clientId)) {
				throw new DomainException(ResponseCode.AUT_004);
			}
		}
		return turns.findAttentionsByClient(clientId).stream()
				.map(attention -> view(requireTurn(attention.turnId()), attention)).toList();
	}

	@Transactional
	public TurnResponse take(long turnId) {
		long cashId = guard.requireOpenCashId();
		Turn current = requireTurn(turnId);
		if (current.cashId() != null && current.cashId() != cashId) {
			throw new DomainException(ResponseCode.NEG_017, "El turno está asignado a otra caja");
		}
		UserAccount cashier = currentUser.require();
		if (current.cashId() == null) {
			current = turns.save(current.assign(cashId, cashier.id()));
		}
		guard.requireCashierSessionOn(current.cashId());
		Attention attention = turns.findAttentionByTurn(turnId)
				.orElseThrow(() -> new DomainException(ResponseCode.NEG_018,
						"El turno no tiene cliente. Búscalo por identificación y asígnalo a la atención"));
		if (attention.status() == AttentionStatusEnum.SOL) {
			attention = turns.saveAttention(attention.advance(AttentionStatusEnum.CUR));
		} else if (attention.status() != AttentionStatusEnum.CUR) {
			throw new DomainException(ResponseCode.NEG_019);
		}
		return view(current, attention);
	}

	@Transactional
	public TurnResponse attend(long turnId, AttendTurnRequest request) {
		Turn turn = requireTurn(turnId);
		if (turn.cashId() == null) {
			long cashId = guard.requireOpenCashId();
			turn = turns.save(turn.assign(cashId, currentUser.require().id()));
		}
		guard.requireCashierSessionOn(turn.cashId());
		if (turns.findAttentionByTurn(turnId).isPresent()) {
			throw new DomainException(ResponseCode.NEG_018);
		}
		Client client = guard.requireClientReady(request.clientId());
		Attention saved = turns.saveAttention(Attention.start(turn.id(), client.id(), turn.attentionTypeId()));
		return view(turn, saved);
	}

	@Transactional
	public TurnResponse advance(long attentionId, AttentionStatusEnum status) {
		Attention current = turns.findAttentionById(attentionId)
				.orElseThrow(() -> new EntityNotFoundException("Atención", attentionId));
		Turn turn = requireTurn(current.turnId());
		guard.requireCashierSessionOn(turn.cashId());
		return view(turn, turns.saveAttention(current.advance(status)));
	}

	private Turn requireTurn(long turnId) {
		return turns.findById(turnId).orElseThrow(() -> new EntityNotFoundException("Turno", turnId));
	}

	private static TurnResponse view(Turn turn, Attention attention) {
		return new TurnResponse(turn.id(), turn.code().value(), turn.attentionTypeId(),
				attention == null ? null : attention.status().code(), attention == null ? null : attention.id(),
				turn.cashId(), attention == null ? null : attention.clientId());
	}
}
