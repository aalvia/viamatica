package com.viamatica.caja.application.service;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.opencsv.CSVReader;
import com.viamatica.caja.application.dto.BulkImportResponse;
import com.viamatica.caja.application.dto.BulkImportResponse.RowError;
import com.viamatica.caja.application.dto.ClientRequest;
import com.viamatica.caja.application.dto.UserRequest;
import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.domain.model.enums.RoleEnum;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Service
public class BulkImportService {

	private final UserService users;
	private final ClientService clients;
	private final Validator validator;

	public BulkImportService(UserService users, ClientService clients, Validator validator) {
		this.users = users;
		this.clients = clients;
		this.validator = validator;
	}

	public BulkImportResponse importUsers(MultipartFile file) {
		List<String[]> rows = read(file, 4);
		List<RowError> errors = new ArrayList<>();
		int created = 0;
		for (int index = 0; index < rows.size(); index++) {
			String[] columns = rows.get(index);
			int rowNumber = index + 2;
			try {
				RoleEnum role = RoleEnum.fromName(columns[3].trim());
				if (role != RoleEnum.GESTOR && role != RoleEnum.CAJERO) {
					throw new DomainException(ResponseCode.AUT_004, "Solo se pueden importar gestores y cajeros");
				}
				UserRequest request = new UserRequest(columns[0].trim(), columns[1].trim(), columns[2].trim(), role);
				rejectViolations(validator.validate(request));
				users.create(request);
				created++;
			} catch (RuntimeException exception) {
				errors.add(new RowError(rowNumber, exception.getMessage()));
			}
		}
		return new BulkImportResponse(created, errors);
	}

	public BulkImportResponse importClients(MultipartFile file) {
		List<String[]> rows = read(file, 7);
		List<RowError> errors = new ArrayList<>();
		int created = 0;
		for (int index = 0; index < rows.size(); index++) {
			String[] columns = rows.get(index);
			int rowNumber = index + 2;
			try {
				ClientRequest request = new ClientRequest(columns[0].trim(), columns[1].trim(), columns[2].trim(),
						columns[3].trim(), columns[4].trim(), columns[5].trim(), columns[6].trim());
				rejectViolations(validator.validate(request));
				clients.create(request);
				created++;
			} catch (RuntimeException exception) {
				errors.add(new RowError(rowNumber, exception.getMessage()));
			}
		}
		return new BulkImportResponse(created, errors);
	}

	private void rejectViolations(Set<? extends ConstraintViolation<?>> violations) {
		if (!violations.isEmpty()) {
			throw new DomainException(ResponseCode.VAL_001, violations.iterator().next().getMessage());
		}
	}

	private List<String[]> read(MultipartFile file, int columns) {
		String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
		try {
			if (name.endsWith(".csv")) {
				return readCsv(file, columns);
			}
			if (name.endsWith(".xlsx")) {
				return readExcel(file, columns);
			}
		} catch (DomainException exception) {
			throw exception;
		} catch (Exception exception) {
			throw new DomainException(ResponseCode.VAL_001, "No se pudo leer el archivo");
		}
		throw new DomainException(ResponseCode.VAL_001, "El archivo debe ser .xlsx o .csv");
	}

	private List<String[]> readCsv(MultipartFile file, int columns) throws Exception {
		try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
			List<String[]> all = reader.readAll();
			if (all.size() <= 1) {
				throw new DomainException(ResponseCode.VAL_001, "El archivo no tiene filas");
			}
			List<String[]> rows = new ArrayList<>();
			for (int index = 1; index < all.size(); index++) {
				rows.add(normalize(all.get(index), columns));
			}
			return rows;
		}
	}

	private List<String[]> readExcel(MultipartFile file, int columns) throws Exception {
		DataFormatter formatter = new DataFormatter();
		try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
			Sheet sheet = workbook.getSheetAt(0);
			if (sheet.getLastRowNum() < 1) {
				throw new DomainException(ResponseCode.VAL_001, "El archivo no tiene filas");
			}
			List<String[]> rows = new ArrayList<>();
			for (int index = 1; index <= sheet.getLastRowNum(); index++) {
				Row row = sheet.getRow(index);
				if (row == null) {
					continue;
				}
				String[] values = new String[columns];
				for (int column = 0; column < columns; column++) {
					values[column] = formatter.formatCellValue(row.getCell(column));
				}
				rows.add(values);
			}
			return rows;
		}
	}

	private String[] normalize(String[] source, int columns) {
		String[] values = new String[columns];
		for (int index = 0; index < columns; index++) {
			values[index] = source != null && index < source.length && source[index] != null ? source[index] : "";
		}
		return values;
	}
}
