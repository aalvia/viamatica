package com.viamatica.caja.application.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.DashboardResponse;
import com.viamatica.caja.application.dto.DashboardResponse.CashIndicator;
import com.viamatica.caja.application.dto.DashboardResponse.CashierIndicator;
import com.viamatica.caja.application.dto.DashboardResponse.GestorIndicator;
import com.viamatica.caja.application.dto.HomeSummaryResponse;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.application.dto.UserResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.UserSession;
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
	private final ZoneId zone;

	public DashboardService(CurrentUser currentUser, UserRepository users, UserSessionRepository sessions,
			CashRepository cashes, TurnRepository turns, ClientRepository clients,
			@Value("${app.time-zone:America/Guayaquil}") String timeZone) {
		this.currentUser = currentUser;
		this.users = users;
		this.sessions = sessions;
		this.cashes = cashes;
		this.turns = turns;
		this.clients = clients;
		this.zone = ZoneId.of(timeZone);
	}

	@Transactional(readOnly = true)
	public DashboardResponse indicators(Instant from, Instant to) {
		UserAccount actor = currentUser.require();
		if (actor.role() != RoleEnum.ADMINISTRADOR) {
			throw new DomainException(ResponseCode.AUT_004);
		}
		Instant start = from == null ? startOfToday() : from;
		Instant end = to == null ? Instant.now() : to;
		if (end.isBefore(start)) {
			throw new DomainException(ResponseCode.VAL_001, "La fecha final debe ser posterior a la inicial");
		}
		List<UserAccount> all = users.findAllIncludingInactive();
		List<UserAccount> current = all.stream().filter(user -> user.status() != UserStatusEnum.INA).toList();
		Map<Long, String> usernames = all.stream()
				.collect(Collectors.toMap(UserAccount::id, user -> user.username().value()));
		Map<Long, Long> logins = sessions.findByLoginBetween(start, end).stream()
				.collect(Collectors.groupingBy(UserSession::userId, Collectors.counting()));
		Map<Long, Attention> attentions = attentionsByTurn();
		List<Turn> inRange = turns.findAll().stream().filter(turn -> within(turn.occurredAt(), start, end)).toList();

		List<CashRegister> cashList = cashes.findAll();
		Map<Long, List<CashAssignment>> assignments = cashList.stream()
				.collect(Collectors.toMap(CashRegister::id, cash -> cashes.findActiveAssignments(cash.id())));

		List<CashIndicator> cashDetail = cashList.stream().map(cash -> {
			List<CashAssignment> assigned = assignments.get(cash.id());
			String operatedBy = assigned.stream().filter(CashAssignment::sessionActive)
					.map(assignment -> usernames.get(assignment.userId())).findFirst().orElse(null);
			List<Turn> cashTurns = inRange.stream().filter(turn -> cash.id().equals(turn.cashId())).toList();
			return new CashIndicator(cash.id(), cash.description(), assigned.size(), operatedBy, cashTurns.size(),
					cashTurns.stream().filter(turn -> finished(turn, attentions)).count());
		}).toList();

		List<CashierIndicator> cashierDetail = current.stream().filter(user -> user.role() == RoleEnum.CAJERO)
				.map(user -> {
					List<CashAssignment> own = assignments.values().stream().flatMap(List::stream)
							.filter(assignment -> assignment.userId() == user.id()).toList();
					String names = own.stream().map(assignment -> describe(cashList, assignment.cashId()))
							.collect(Collectors.joining(", "));
					boolean operating = own.stream().anyMatch(CashAssignment::sessionActive);
					return new CashierIndicator(user.username().value(), user.status().code(), names, operating,
							logins.getOrDefault(user.id(), 0L));
				}).toList();

		List<GestorIndicator> gestorDetail = current.stream().filter(user -> user.role() == RoleEnum.GESTOR)
				.map(user -> new GestorIndicator(user.username().value(), user.status().code(),
						inRange.stream().filter(turn -> user.id().equals(turn.gestorId())).count(),
						all.stream().filter(created -> user.id().equals(created.createdBy()))
								.filter(created -> within(created.createdAt(), start, end)).count(),
						logins.getOrDefault(user.id(), 0L)))
				.toList();

		long activeSessions = sessions.countActive();
		long withoutSession = all.stream().filter(user -> user.status() == UserStatusEnum.ACT)
				.filter(user -> sessions.findActiveByUser(user.id()).isEmpty()).count();
		return new DashboardResponse(activeSessions, withoutSession, count(all, UserStatusEnum.BLO),
				count(all, UserStatusEnum.PEN), count(all, UserStatusEnum.INA), cashList.size(),
				current.stream().filter(user -> user.role() == RoleEnum.CAJERO).count(),
				current.stream().filter(user -> user.role() == RoleEnum.GESTOR).count(), inRange.size(),
				inRange.stream().filter(turn -> finished(turn, attentions)).count(), cashDetail, cashierDetail,
				gestorDetail);
	}

	@Transactional(readOnly = true)
	public HomeSummaryResponse summary() {
		UserAccount actor = currentUser.require();
		Instant start = startOfToday();
		Map<Long, Attention> attentions = attentionsByTurn();
		List<Turn> today = turns.findAll().stream().filter(turn -> !turn.occurredAt().isBefore(start)).toList();
		long turnsToday = switch (actor.role()) {
			case ADMINISTRADOR -> today.stream().filter(turn -> finished(turn, attentions)).count();
			case GESTOR -> today.stream().filter(turn -> actor.id().equals(turn.gestorId())).count();
			case CAJERO -> {
				Set<Long> own = cashes.findAll().stream()
						.filter(cash -> cashes.findAssignment(actor.id(), cash.id()).isPresent())
						.map(CashRegister::id).collect(Collectors.toSet());
				yield today.stream().filter(turn -> turn.cashId() != null && own.contains(turn.cashId()))
						.filter(turn -> finished(turn, attentions)).count();
			}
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
			List<Attention> own = turns.findAttentionsByClient(client.id());
			requested = map(own, AttentionStatusEnum.SOL);
			inProgress = map(own, AttentionStatusEnum.CUR);
			finished = map(own, AttentionStatusEnum.FIN);
			needsContractTurn = own.isEmpty();
		}
		return new HomeSummaryResponse(toUser(actor), turnsToday, pending, requested, inProgress, finished,
				needsContractTurn);
	}

	private Instant startOfToday() {
		return LocalDate.now(zone).atStartOfDay(zone).toInstant();
	}

	private Map<Long, Attention> attentionsByTurn() {
		return turns.findAttentions().stream().collect(Collectors.toMap(Attention::turnId, Function.identity()));
	}

	private static boolean finished(Turn turn, Map<Long, Attention> attentions) {
		Attention attention = attentions.get(turn.id());
		return attention != null && attention.status() == AttentionStatusEnum.FIN;
	}

	private static boolean within(Instant instant, Instant start, Instant end) {
		return instant != null && !instant.isBefore(start) && !instant.isAfter(end);
	}

	private static long count(List<UserAccount> all, UserStatusEnum status) {
		return all.stream().filter(user -> user.status() == status).count();
	}

	private static String describe(List<CashRegister> cashList, long cashId) {
		return cashList.stream().filter(cash -> cash.id() == cashId).map(CashRegister::description).findFirst()
				.orElse(String.valueOf(cashId));
	}

	private List<TurnResponse> map(List<Attention> attentions, AttentionStatusEnum status) {
		return attentions.stream().filter(attention -> attention.status() == status).map(attention -> {
			Turn turn = turns.findById(attention.turnId())
					.orElseThrow(() -> new EntityNotFoundException("Turno", attention.turnId()));
			return new TurnResponse(turn.id(), turn.code().value(), attention.attentionTypeId(), status.code(),
					attention.id(), turn.cashId(), attention.clientId());
		}).toList();
	}

	private UserResponse toUser(UserAccount user) {
		return new UserResponse(user.id(), user.username().value(), user.email().value(), user.role().name(),
				user.status().code());
	}
}
