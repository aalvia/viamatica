package com.viamatica.caja.application.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.DashboardResponse;
import com.viamatica.caja.application.dto.HomeSummaryResponse;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.application.dto.UserResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.domain.repository.TurnRepository;
import com.viamatica.caja.domain.repository.UserRepository;
import com.viamatica.caja.domain.repository.UserSessionRepository;

@Service
public class DashboardService {

	private final CurrentUser currentUser;
	private final UserRepository users;
	private final UserSessionRepository sessions;
	private final CashRepository cashes;
	private final TurnRepository turns;
	private final ClientRepository clients;

	public DashboardService(CurrentUser currentUser, UserRepository users, UserSessionRepository sessions,
			CashRepository cashes, TurnRepository turns, ClientRepository clients) {
		this.currentUser = currentUser;
		this.users = users;
		this.sessions = sessions;
		this.cashes = cashes;
		this.turns = turns;
		this.clients = clients;
	}

	@Transactional(readOnly = true)
	public DashboardResponse indicators(Instant from, Instant to) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		Instant start = from == null ? Instant.now().truncatedTo(ChronoUnit.DAYS) : from;
		Instant end = to == null ? Instant.now() : to;
		List<UserAccount> visible = users.findAll();
		long blocked = visible.stream().filter(user -> user.status() == UserStatusEnum.BLO).count();
		long activeSessions = sessions.countActive();
		long withoutSession = visible.stream()
				.filter(user -> user.status() != UserStatusEnum.BLO)
				.filter(user -> sessions.findActiveByUser(user.id()).isEmpty())
				.count();
		long turnsInRange = turns.findAll().stream()
				.filter(turn -> !turn.occurredAt().isBefore(start) && !turn.occurredAt().isAfter(end))
				.count();
		return new DashboardResponse(activeSessions, withoutSession, blocked, cashes.findAll().size(),
				visible.stream().filter(user -> user.role() == RoleEnum.CAJERO).count(),
				visible.stream().filter(user -> user.role() == RoleEnum.GESTOR).count(), turnsInRange);
	}

	@Transactional(readOnly = true)
	public HomeSummaryResponse summary() {
		UserAccount actor = currentUser.require();
		Instant start = Instant.now().truncatedTo(ChronoUnit.DAYS);
		List<Turn> today = turns.findAll().stream().filter(turn -> !turn.occurredAt().isBefore(start)).toList();
		long turnsToday = switch (actor.role()) {
			case ADMINISTRADOR -> today.size();
			case GESTOR -> today.stream().filter(turn -> actor.id().equals(turn.gestorId())).count();
			case CAJERO -> today.size();
			case CLIENTE -> 0;
		};
		List<UserResponse> pending = actor.role() == RoleEnum.GESTOR
				? users.findPendingCreatedBy(actor.id()).stream().map(this::toUser).toList()
				: List.of();
		List<TurnResponse> requested = List.of();
		List<TurnResponse> inProgress = List.of();
		List<TurnResponse> finished = List.of();
		boolean needsContractTurn = false;
		if (actor.role() == RoleEnum.CLIENTE) {
			var client = clients.findByUserId(actor.id())
					.orElseThrow(() -> new EntityNotFoundException("Cliente", actor.id()));
			List<Attention> attentions = turns.findAttentionsByClient(client.id());
			requested = map(attentions, AttentionStatusEnum.SOL);
			inProgress = map(attentions, AttentionStatusEnum.CUR);
			finished = map(attentions, AttentionStatusEnum.FIN);
			needsContractTurn = attentions.isEmpty();
		}
		return new HomeSummaryResponse(toUser(actor), turnsToday, pending, requested, inProgress, finished,
				needsContractTurn);
	}

	private List<TurnResponse> map(List<Attention> attentions, AttentionStatusEnum status) {
		return attentions.stream().filter(attention -> attention.status() == status).map(attention -> {
			Turn turn = turns.findById(attention.turnId())
					.orElseThrow(() -> new EntityNotFoundException("Turno", attention.turnId()));
			return new TurnResponse(turn.id(), turn.code().value(), attention.attentionTypeId(), status.code(),
					attention.id());
		}).toList();
	}

	private UserResponse toUser(UserAccount user) {
		return new UserResponse(user.id(), user.username().value(), user.email().value(), user.role().name(),
				user.status().code());
	}
}
