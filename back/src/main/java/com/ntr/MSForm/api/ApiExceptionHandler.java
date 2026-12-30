package com.ntr.MSForm.api;

import com.ntr.MSForm.auth.InvalidCredentialsException;
import com.ntr.MSForm.people.DuplicateEmailException;
import com.ntr.MSForm.people.PersonNotFoundException;
import com.ntr.MSForm.teams.TeamNotFoundException;
import com.ntr.MSForm.teams.TeamAccessException;
import com.ntr.MSForm.teams.TeamValidationException;
import com.ntr.MSForm.forms.FormAccessException;
import com.ntr.MSForm.forms.FormInactiveException;
import com.ntr.MSForm.forms.FormNotFoundException;
import com.ntr.MSForm.forms.FormPreconditionException;
import com.ntr.MSForm.forms.FormValidationException;
import com.ntr.MSForm.forms.FormMissingPreconditionException;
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

	@ExceptionHandler(TeamNotFoundException.class)
	public ResponseEntity<ApiError> teamNotFound(TeamNotFoundException exception) {
		return error(HttpStatus.NOT_FOUND, "not_found", exception.getMessage());
	}

	@ExceptionHandler(TeamValidationException.class)
	public ResponseEntity<ApiError> invalidTeam(TeamValidationException exception) {
		return error(HttpStatus.BAD_REQUEST, "bad_request", exception.getMessage());
	}

	@ExceptionHandler(TeamAccessException.class)
	public ResponseEntity<ApiError> forbiddenTeam(TeamAccessException exception) {
		return error(HttpStatus.FORBIDDEN, "forbidden", exception.getMessage());
	}

	@ExceptionHandler(FormAccessException.class)
	public ResponseEntity<ApiError> forbiddenForm(FormAccessException exception) {
		return error(HttpStatus.FORBIDDEN, "forbidden", exception.getMessage());
	}

	@ExceptionHandler(FormNotFoundException.class)
	public ResponseEntity<ApiError> formNotFound(FormNotFoundException exception) {
		return error(HttpStatus.NOT_FOUND, "not_found", exception.getMessage());
	}

	@ExceptionHandler(FormInactiveException.class)
	public ResponseEntity<ApiError> inactiveFormTeam(FormInactiveException exception) {
		return error(HttpStatus.FORBIDDEN, "team_inactive", exception.getMessage());
	}

	@ExceptionHandler(FormPreconditionException.class)
	public ResponseEntity<ApiError> failedFormPrecondition(FormPreconditionException exception) {
		return error(HttpStatus.PRECONDITION_FAILED, "precondition_failed", exception.getMessage());
	}

	@ExceptionHandler(FormMissingPreconditionException.class)
	public ResponseEntity<ApiError> missingFormPrecondition(FormMissingPreconditionException exception) {
		return error(HttpStatus.PRECONDITION_REQUIRED, "precondition_required", exception.getMessage());
	}

	@ExceptionHandler(FormValidationException.class)
	public ResponseEntity<ApiError> invalidForm(FormValidationException exception) {
		return error(HttpStatus.BAD_REQUEST, "bad_request", exception.getMessage());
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
