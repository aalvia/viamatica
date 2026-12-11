package com.viamatica.caja.application.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.viamatica.caja.application.dto.ClientRegistrationRequest;
import com.viamatica.caja.application.dto.ContractTurnRequest;
import com.viamatica.caja.application.dto.LoginRequest;
import com.viamatica.caja.application.dto.MenuOptionResponse;
import com.viamatica.caja.application.dto.LoginResponse;
import com.viamatica.caja.application.dto.PasswordRecoveryRequest;
import com.viamatica.caja.application.dto.PasswordRecoveryResponse;
import com.viamatica.caja.application.dto.PasswordResetRequest;
import com.viamatica.caja.application.dto.RegistrationResponse;
import com.viamatica.caja.application.dto.RegistrationTurnResponse;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.Attention;
import com.viamatica.caja.domain.model.AttentionType;
import com.viamatica.caja.domain.model.CashAssignment;
import com.viamatica.caja.domain.model.CashRegister;
import com.viamatica.caja.domain.model.Client;
import com.viamatica.caja.domain.model.Turn;
import com.viamatica.caja.domain.model.UserAccount;
import com.viamatica.caja.domain.model.UserSession;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ClientStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;
import com.viamatica.caja.domain.model.enums.UserStatusEnum;
import com.viamatica.caja.domain.model.vo.AddressLine;
import com.viamatica.caja.domain.model.vo.EmailAddress;
import com.viamatica.caja.domain.model.vo.HashedPassword;
import com.viamatica.caja.domain.model.vo.Identification;
import com.viamatica.caja.domain.model.vo.PhoneNumber;
import com.viamatica.caja.domain.model.vo.PlainPassword;
import com.viamatica.caja.domain.model.vo.Username;
import com.viamatica.caja.domain.repository.CashRepository;
import com.viamatica.caja.domain.repository.ClientRepository;
import com.viamatica.caja.domain.repository.MenuRepository;
import com.viamatica.caja.domain.repository.TurnRepository;
import com.viamatica.caja.domain.repository.UserRepository;
import com.viamatica.caja.domain.repository.UserSessionRepository;
import com.viamatica.caja.domain.security.PasswordHasher;
import com.viamatica.caja.infrastructure.security.JwtTokenService;

@Service
public class AuthService {

	private final UserRepository users;
	private final ClientRepository clients;
	private final TurnRepository turns;
	private final UserSessionRepository sessions;
	private final CashRepository cashes;
	private final MenuRepository menus;
	private final PasswordHasher passwordHasher;
	private final JwtTokenService tokens;

	public AuthService(UserRepository users, ClientRepository clients, TurnRepository turns,
			UserSessionRepository sessions, CashRepository cashes, MenuRepository menus, PasswordHasher passwordHasher,
			JwtTokenService tokens) {
		this.users = users;
		this.clients = clients;
		this.turns = turns;
		this.sessions = sessions;
		this.cashes = cashes;
		this.menus = menus;
		this.passwordHasher = passwordHasher;
		this.tokens = tokens;
	}

	@Transactional(readOnly = true)
	public List<MenuOptionResponse> menu(UserAccount user) {
		return menus.findByRole(user.role()).stream()
				.map(option -> new MenuOptionResponse(option.id(), option.label(), option.route(), option.icon(),
						option.displayOrder()))
				.toList();
	}

	@Transactional
	public LoginResponse login(LoginRequest request) {
		UserAccount user = authenticate(request.username(), request.password(), true);
		sessions.findActiveByUser(user.id()).ifPresent(session -> sessions.close(session.id(), Instant.now()));
		sessions.open(UserSession.open(user.id(), Instant.now()));
		return new LoginResponse(tokens.generateAccessToken(user), "Bearer", tokens.accessMinutes(),
				user.username().value(), user.role().name());
	}

	@Transactional
	public void logout(UserAccount user) {
		sessions.findActiveByUser(user.id()).ifPresent(session -> sessions.close(session.id(), Instant.now()));
		if (user.role() != RoleEnum.CAJERO) {
			return;
		}
		for (CashRegister cash : cashes.findAll()) {
			cashes.findAssignment(user.id(), cash.id()).filter(CashAssignment::sessionActive)
					.ifPresent(assignment -> cashes.saveAssignment(assignment.closeSession()));
		}
	}

	@Transactional(readOnly = true)
	public PasswordRecoveryResponse recoverPassword(PasswordRecoveryRequest request) {
		UserAccount user = users.findByUsername(request.username())
				.orElseThrow(() -> new EntityNotFoundException("Usuario", request.username()));
		requireRecoverable(user);
		return new PasswordRecoveryResponse(tokens.generateResetToken(user), tokens.resetMinutes());
	}

	@Transactional
	public void resetPassword(PasswordResetRequest request) {
		var principal = tokens.parseResetToken(request.resetToken());
		new PlainPassword(request.password());
		UserAccount user = users.findById(principal.userId())
				.orElseThrow(() -> new EntityNotFoundException("Usuario", principal.userId()));
		requireRecoverable(user);
		users.save(UserAccount.restore(user.id(), user.username(), user.email(),
				new HashedPassword(passwordHasher.hash(request.password())), user.role(), user.status(),
				user.createdAt(), user.createdBy(), user.approvedBy(), user.approvedAt()));
	}

	@Transactional
	public RegistrationResponse registerClient(ClientRegistrationRequest request) {
		new PlainPassword(request.password());
		if (users.existsByUsername(request.username())) {
			throw new DomainException(ResponseCode.NEG_001);
		}
		if (clients.findByIdentification(request.identification()).isPresent()) {
			throw new DomainException(ResponseCode.NEG_002);
		}
		UserAccount savedUser = users.save(UserAccount.restore(null, new Username(request.username()),
				new EmailAddress(request.email()), new HashedPassword(passwordHasher.hash(request.password())),
				RoleEnum.CLIENTE, UserStatusEnum.PEN, Instant.now(), null, null, null));
		Client savedClient = clients.save(Client.restore(null, request.name(), request.lastName(),
				new Identification(request.identification()), new EmailAddress(request.email()),
				new PhoneNumber(request.phoneNumber()), AddressLine.address(request.address()),
				AddressLine.reference(request.referenceAddress()), ClientStatusEnum.ACT, savedUser.id()));
		return new RegistrationResponse(savedUser.id(), savedClient.id(), savedUser.username().value(),
				savedUser.status().code());
	}

	@Transactional
	public RegistrationTurnResponse requestContractTurn(ContractTurnRequest request) {
		UserAccount user = authenticate(request.username(), request.password(), false);
		if (user.role() != RoleEnum.CLIENTE) {
			throw new DomainException(ResponseCode.NEG_012);
		}
		if (user.status() != UserStatusEnum.PEN) {
			throw new DomainException(ResponseCode.VAL_001, "El registro del cliente ya fue finalizado");
		}
		Client client = clients.findByUserId(user.id())
				.orElseThrow(() -> new EntityNotFoundException("Cliente", user.id()));
		return finishContractTurn(user, client);
	}

	@Transactional
	public RegistrationTurnResponse requestOwnContractTurn(UserAccount user) {
		if (user.role() != RoleEnum.CLIENTE) {
			throw new DomainException(ResponseCode.NEG_012);
		}
		Client client = clients.findByUserId(user.id())
				.orElseThrow(() -> new EntityNotFoundException("Cliente", user.id()));
		if (!turns.findAttentionsByClient(client.id()).isEmpty()) {
			throw new DomainException(ResponseCode.VAL_001, "El registro del cliente ya fue finalizado");
		}
		return finishContractTurn(user, client);
	}

	private RegistrationTurnResponse finishContractTurn(UserAccount user, Client client) {
		AttentionType contractType = turns.findAttentionTypes().stream()
				.filter(type -> "AC".equals(type.prefix()))
				.findFirst()
				.orElseThrow(() -> new DomainException(ResponseCode.NEG_015));
		Turn turn = turns.generate(contractType.id());
		Attention attention = turns.saveAttention(
				Attention.restore(null, turn.id(), client.id(), contractType.id(), AttentionStatusEnum.SOL));
		UserAccount approved = user.status() == UserStatusEnum.PEN ? users.save(user.approve(user.id(), Instant.now()))
				: user;
		return new RegistrationTurnResponse(approved.id(), approved.status().code(),
				new TurnResponse(turn.id(), turn.code().value(), turn.attentionTypeId(), AttentionStatusEnum.SOL.code(),
						attention.id(), turn.cashId(), client.id()));
	}

	private static void requireRecoverable(UserAccount user) {
		if (user.status() == UserStatusEnum.BLO) {
			throw new DomainException(ResponseCode.AUT_006);
		}
		if (user.status() == UserStatusEnum.INA) {
			throw new DomainException(ResponseCode.AUT_007);
		}
	}

	private UserAccount authenticate(String username, String password, boolean requireActive) {
		UserAccount user = users.findByUsername(username)
				.orElseThrow(() -> new DomainException(ResponseCode.AUT_001));
		if (!passwordHasher.matches(password, user.password().value())) {
			throw new DomainException(ResponseCode.AUT_001);
		}
		if (user.status() == UserStatusEnum.BLO) {
			throw new DomainException(ResponseCode.AUT_006);
		}
		if (user.status() == UserStatusEnum.PEN && requireActive) {
			throw new DomainException(ResponseCode.AUT_005,
					"Debe solicitar el turno de contratación para finalizar el registro");
		}
		if (user.status() == UserStatusEnum.INA) {
			throw new DomainException(ResponseCode.AUT_007);
		}
		return user;
	}
}
