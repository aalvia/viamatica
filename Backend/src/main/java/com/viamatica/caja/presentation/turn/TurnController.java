package com.viamatica.caja.presentation.turn;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.viamatica.caja.application.dto.AttendTurnRequest;
import com.viamatica.caja.application.dto.GenerateTurnRequest;
import com.viamatica.caja.application.dto.TurnAssignRequest;
import com.viamatica.caja.application.dto.TurnResponse;
import com.viamatica.caja.application.service.TurnService;
import com.viamatica.caja.domain.model.enums.AttentionStatusEnum;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/turns")
public class TurnController {

	private final TurnService turns;

	public TurnController(TurnService turns) {
		this.turns = turns;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR','CAJERO')")
	ApiResponse<List<TurnResponse>> findAll() {
		return ApiResponse.of(ResponseCode.SUC_000, turns.findAll());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR','CAJERO')")
	ApiResponse<TurnResponse> findById(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_000, turns.findById(id));
	}

	@GetMapping("/client/{clientId}")
	@PreAuthorize("hasAnyRole('CAJERO','CLIENTE')")
	ApiResponse<List<TurnResponse>> findByClient(@PathVariable long clientId) {
		return ApiResponse.of(ResponseCode.SUC_000, turns.findByClient(clientId));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAnyRole('GESTOR','CAJERO')")
	ApiResponse<TurnResponse> generate(@Valid @RequestBody GenerateTurnRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, turns.generate(request));
	}

	@PatchMapping("/{id}/assign")
	@PreAuthorize("hasRole('GESTOR')")
	ApiResponse<TurnResponse> assign(@PathVariable long id, @Valid @RequestBody TurnAssignRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, turns.assign(id, request));
	}

	@PostMapping("/{id}/take")
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<TurnResponse> take(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_002, turns.take(id));
	}

	@PostMapping("/{id}/attention")
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<TurnResponse> attend(@PathVariable long id, @Valid @RequestBody AttendTurnRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, turns.attend(id, request));
	}

	@PatchMapping("/attentions/{id}/status/{status}")
	@PreAuthorize("hasRole('CAJERO')")
	ApiResponse<TurnResponse> advance(@PathVariable long id, @PathVariable AttentionStatusEnum status) {
		return ApiResponse.of(ResponseCode.SUC_002, turns.advance(id, status));
	}
}
