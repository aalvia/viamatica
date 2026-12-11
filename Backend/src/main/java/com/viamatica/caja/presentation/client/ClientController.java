package com.viamatica.caja.presentation.client;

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
import com.viamatica.caja.application.dto.ClientRequest;
import com.viamatica.caja.application.dto.ClientResponse;
import com.viamatica.caja.application.service.BulkImportService;
import com.viamatica.caja.application.service.ClientService;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.presentation.response.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/clients")
@PreAuthorize("hasRole('CAJERO')")
public class ClientController {

	private final ClientService clients;
	private final BulkImportService imports;

	public ClientController(ClientService clients, BulkImportService imports) {
		this.clients = clients;
		this.imports = imports;
	}

	@GetMapping
	ApiResponse<List<ClientResponse>> findAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
		return ApiResponse.of(ResponseCode.SUC_000, clients.findAll(includeInactive));
	}

	@GetMapping("/identification/{identification}")
	ApiResponse<ClientResponse> findByIdentification(@PathVariable String identification) {
		return ApiResponse.of(ResponseCode.SUC_000, clients.findByIdentification(identification));
	}

	@GetMapping("/{id}")
	ApiResponse<ClientResponse> findById(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_000, clients.findById(id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<ClientResponse> create(@Valid @RequestBody ClientRequest request) {
		return ApiResponse.of(ResponseCode.SUC_001, clients.create(request));
	}

	@PutMapping("/{id}")
	ApiResponse<ClientResponse> update(@PathVariable long id, @Valid @RequestBody ClientRequest request) {
		return ApiResponse.of(ResponseCode.SUC_002, clients.update(id, request));
	}

	@DeleteMapping("/{id}")
	ApiResponse<Void> deactivate(@PathVariable long id) {
		clients.deactivate(id);
		return ApiResponse.of(ResponseCode.SUC_003, null);
	}

	@PatchMapping("/{id}/activate")
	ApiResponse<ClientResponse> activate(@PathVariable long id) {
		return ApiResponse.of(ResponseCode.SUC_002, clients.activate(id));
	}

	@PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	ApiResponse<BulkImportResponse> importFile(@RequestPart("file") MultipartFile file) {
		return ApiResponse.of(ResponseCode.SUC_001, imports.importClients(file));
	}
}
