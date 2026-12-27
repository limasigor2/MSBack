package com.ntr.MSForm.api;

import com.ntr.MSForm.auth.InvalidCredentialsException;
import com.ntr.MSForm.people.DuplicateEmailException;
import com.ntr.MSForm.people.PersonNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ApiError> invalidCredentials(InvalidCredentialsException exception) {
		return error(HttpStatus.UNAUTHORIZED, "unauthorized", exception.getMessage());
	}

	@ExceptionHandler(PersonNotFoundException.class)
	public ResponseEntity<ApiError> personNotFound(PersonNotFoundException exception) {
		return error(HttpStatus.NOT_FOUND, "not_found", exception.getMessage());
	}

	@ExceptionHandler(DuplicateEmailException.class)
	public ResponseEntity<ApiError> duplicateEmail(DuplicateEmailException exception) {
		return error(HttpStatus.CONFLICT, "conflict", exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> invalidRequest(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(fieldError -> fieldError.getField() + " " + fieldError.getDefaultMessage())
				.orElse("The request is invalid.");
		return error(HttpStatus.BAD_REQUEST, "bad_request", message);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> unreadableRequest(HttpMessageNotReadableException exception) {
		return error(HttpStatus.BAD_REQUEST, "bad_request", "The request body is invalid.");
	}

	private static ResponseEntity<ApiError> error(HttpStatus status, String error, String message) {
		return ResponseEntity.status(status).body(new ApiError(status.value(), error, message));
	}
}
