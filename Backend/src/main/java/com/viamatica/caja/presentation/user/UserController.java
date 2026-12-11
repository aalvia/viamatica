package com.viamatica.caja.presentation.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.viamatica.caja.application.dto.BulkImportResponse;
import com.viamatica.caja.application.dto.UserRequest;
import com.viamatica.caja.application.dto.UserResponse;
import com.viamatica.caja.application.dto.UserUpdateRequest;
import com.viamatica.caja.application.service.BulkImportService;
import com.viamatica.caja.application.service.UserService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserService users;
	private final BulkImportService imports;

	public UserController(UserService users, BulkImportService imports) {
		this.users = users;
		this.imports = imports;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR')")
	ApiResponse<List<UserResponse>> findAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
		return ApiResponse.of(ResponseCode.SUC_000, users.findAll(includeInactive));
	}

	@GetMapping("/pending")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR')")
	ApiResponse<List<UserResponse>> pending() {
		return ApiResponse.of(ResponseCode.SUC_000, users.findPending());
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR')")
	ApiResponse<UserResponse> findById(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_000, users.findById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GESTOR')")
	ApiResponse<UserResponse> create(@Valid @RequestBody UserRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, users.create(request));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<UserResponse> update(@PathVariable long id, @Valid @RequestBody UserUpdateRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, users.update(id, request));
	}

	@PatchMapping("/{id}/approve")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<UserResponse> approve(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_002, users.approve(id));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<Void> deactivate(@PathVariable long id) {
		users.deactivate(id);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	ApiResponse<BulkImportResponse> importFile(@RequestPart("file") MultipartFile file) {
		return ApiResponse.of(ResponseCode.SUC_001, imports.importUsers(file));
	}
}
