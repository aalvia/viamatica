package com.viamatica.caja.presentation.exception;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.viamatica.caja.domain.exception.DomainException;
import com.viamatica.caja.domain.exception.EntityNotFoundException;
import com.viamatica.caja.domain.model.enums.ResponseCode;
import com.viamatica.caja.infrastructure.logging.TraceLogger;
import com.viamatica.caja.presentation.response.ApiResponse;
import com.viamatica.caja.presentation.response.ValidationFieldError;

import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleValidation(MethodArgumentNotValidException exception) {
		List<ValidationFieldError> errors = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> new ValidationFieldError(error.getField(), error.getDefaultMessage()))
				.toList();
		String message = errors.isEmpty() ? ResponseCode.VAL_001.message() : errors.getFirst().message();
		log.warn("Validación rechazada user={} errors={}", TraceLogger.currentUser(), errors);
		return ResponseEntity.badRequest().body(ApiResponse.of(ResponseCode.VAL_001, message, errors));
	}

	@ExceptionHandler(ConstraintViolationException.class)
	ResponseEntity<ApiResponse<List<ValidationFieldError>>> handleConstraint(ConstraintViolationException exception) {
		List<ValidationFieldError> errors = exception.getConstraintViolations().stream()
				.map(violation -> new ValidationFieldError(violation.getPropertyPath().toString(), violation.getMessage()))
				.toList();
		log.warn("Validación rechazada user={} errors={}", TraceLogger.currentUser(), errors);
		return ResponseEntity.badRequest().body(ApiResponse.of(ResponseCode.VAL_001, errors));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException exception) {
		log.warn("Cuerpo de petición ilegible user={}", TraceLogger.currentUser());
		return ResponseEntity.badRequest().body(ApiResponse.of(ResponseCode.VAL_001, null));
	}

	@ExceptionHandler(EntityNotFoundException.class)
	ResponseEntity<ApiResponse<Void>> handleNotFound(EntityNotFoundException exception) {
		log.warn("Registro no encontrado user={} message={}", TraceLogger.currentUser(), exception.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(ApiResponse.of(exception.responseCode(), exception.getMessage(), null));
	}

	@ExceptionHandler(DomainException.class)
	ResponseEntity<ApiResponse<Void>> handleDomain(DomainException exception) {
		log.warn("Regla de negocio user={} code={} message={}", TraceLogger.currentUser(),
				exception.responseCode().code(), exception.getMessage());
		return ResponseEntity.status(statusOf(exception.responseCode()))
				.body(ApiResponse.of(exception.responseCode(), exception.getMessage(), null));
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException exception) {
		log.warn("Autenticación rechazada user={}", TraceLogger.currentUser());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.of(ResponseCode.AUT_001, null));
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException exception) {
		log.warn("Acceso denegado user={}", TraceLogger.currentUser());
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.of(ResponseCode.AUT_004, null));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
		log.error("Error no controlado user={}", TraceLogger.currentUser(), exception);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.of(ResponseCode.ERR_000, null));
	}

	private static HttpStatus statusOf(ResponseCode code) {
		return switch (code) {
			case VAL_001, VAL_002, VAL_003, VAL_004, VAL_005, VAL_006, VAL_007, VAL_008, VAL_009 -> HttpStatus.BAD_REQUEST;
			case AUT_001, AUT_002, AUT_003 -> HttpStatus.UNAUTHORIZED;
			case AUT_004, AUT_005, AUT_006, AUT_007 -> HttpStatus.FORBIDDEN;
			case NEG_009, NEG_015 -> HttpStatus.NOT_FOUND;
			case NEG_001, NEG_002 -> HttpStatus.CONFLICT;
			case ERR_000, ERR_001 -> HttpStatus.INTERNAL_SERVER_ERROR;
			default -> HttpStatus.UNPROCESSABLE_CONTENT;
		};
	}
}
