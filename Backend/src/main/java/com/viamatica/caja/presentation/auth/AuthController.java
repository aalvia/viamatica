package com.viamatica.caja.presentation.auth;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
import com.viamatica.caja.application.service.AuthService;
import com.viamatica.caja.application.service.CurrentUser;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
@SecurityRequirements
public class AuthController {

	private final AuthService authService;
	private final CurrentUser currentUser;

	public AuthController(AuthService authService, CurrentUser currentUser) {
		this.authService = authService;
		this.currentUser = currentUser;
	}

	@GetMapping("/menu")
	ApiResponse<List<MenuOptionResponse>> menu() {
		return ApiResponse.of(ResponseCode.SUC_000, authService.menu(currentUser.require()));
	}

	@PostMapping("/login")
	ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.of(ResponseCode.SUC_000, authService.login(request));
	}

	@PostMapping("/logout")
	ApiResponse<Void> logout() {
		authService.logout(currentUser.require());
		return ApiResponse.of(ResponseCode.SUC_002, null);
	}

	@PostMapping("/password-recovery")
	ApiResponse<PasswordRecoveryResponse> recover(@Valid @RequestBody PasswordRecoveryRequest request) {
		return ApiResponse.of(ResponseCode.SUC_000, authService.recoverPassword(request));
	}

	@PostMapping("/password-reset")
	ApiResponse<Void> reset(@Valid @RequestBody PasswordResetRequest request) {
		authService.resetPassword(request);
		return ApiResponse.of(ResponseCode.SUC_002, null);
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<RegistrationResponse> register(@Valid @RequestBody ClientRegistrationRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, authService.registerClient(request));
	}

	@PostMapping("/register/turn")
	ApiResponse<RegistrationTurnResponse> requestTurn(@Valid @RequestBody ContractTurnRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, authService.requestContractTurn(request));
	}

	@PostMapping("/contract-turn")
	ApiResponse<RegistrationTurnResponse> ownContractTurn() {
		return ApiResponse.of(ResponseCode.SUC_001, authService.requestOwnContractTurn(currentUser.require()));
	}
}
