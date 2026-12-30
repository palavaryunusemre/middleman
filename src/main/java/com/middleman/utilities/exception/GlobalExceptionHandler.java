package com.middleman.utilities.exception;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.middleman.utilities.result.Result;

import static com.middleman.config.Messages.*;
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<Result> handleNotFound(ResourceNotFoundException ex) {
		return body(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<Result> handleBadRequest(BadRequestException ex) {
		return body(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<Result> handleBadCredentials(BadCredentialsException ex) {
		return body(HttpStatus.UNAUTHORIZED, UNAUTHORIZED, null);
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<Result> handleUnauthorized(UnauthorizedException ex) {
		return body(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Result> handleValidation(MethodArgumentNotValidException ex) {
		List<String> errors = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + ": " + e.getDefaultMessage())
				.toList();
		return body(HttpStatus.BAD_REQUEST, VALIDATION_ERROR, errors);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Result> handleUnexpected(Exception ex) {
		log.error("Unhandled exception", ex);
		return body(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR, null);
	}

	private ResponseEntity<Result> body(HttpStatus status, String message, List<String> errors) {
		if (status.is4xxClientError()) {
			log.warn("{} - {} {}", status.value(), message, errors == null ? "" : errors);
		}
		return ResponseEntity.status(status).body(Result.error(status.value(), message, errors));
	}
}
