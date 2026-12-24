package com.blossom.ecommerce.infrastructure.web.error;

import com.blossom.ecommerce.domain.exception.DomainException;
import com.blossom.ecommerce.domain.exception.EmailAlreadyInUseException;
import com.blossom.ecommerce.domain.exception.InsufficientStockException;
import com.blossom.ecommerce.domain.exception.InvalidCredentialsException;
import com.blossom.ecommerce.domain.exception.InvalidFieldException;
import com.blossom.ecommerce.domain.exception.InvalidOrderStatusException;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns the exceptions of the controllers into errors with a status and a JSON body. */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final String INVALID_FIELD = "INVALID_FIELD";

	@ExceptionHandler
	ProblemDetail handleInvalidField(InvalidFieldException error) {
		return invalidFields(error.getMessage(), Map.of(error.field(), error.getMessage()));
	}

	@ExceptionHandler
	ProblemDetail handleDomainError(DomainException error) {
		return Problems.of(statusOf(error), error.code(), error.getMessage());
	}

	/** Spring Security answers these with 401 or 403, so they must not become a 500. */
	@ExceptionHandler({ AccessDeniedException.class, AuthenticationException.class })
	void leaveToSpringSecurity(RuntimeException error) {
		throw error;
	}

	/** The details go only to the log, because they can show how the application works inside. */
	@ExceptionHandler
	ProblemDetail handleUnexpected(Exception error) {
		logger.error("Unexpected error", error);
		return Problems.of(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Something went wrong");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException error,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> messages = error.getBindingResult()
			.getFieldErrors()
			.stream()
			.collect(Collectors.toMap(FieldError::getField, ApiExceptionHandler::messageOf, (first, _) -> first));
		ProblemDetail problem = invalidFields("Some fields are not valid", messages);
		return handleExceptionInternal(error, problem, headers, status, request);
	}

	/** The errors of Spring have no code, so they get the name of the status, for example {@code NOT_FOUND}. */
	@Override
	protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers, HttpStatusCode status,
			WebRequest request) {
		if (body instanceof ProblemDetail problem && !Problems.hasCode(problem)) {
			Problems.addCode(problem, HttpStatus.valueOf(status.value()).name());
		}
		return super.createResponseEntity(body, headers, status, request);
	}

	private static HttpStatus statusOf(DomainException error) {
		return switch (error) {
			case InvalidFieldException _ -> HttpStatus.BAD_REQUEST;
			case InvalidCredentialsException _ -> HttpStatus.UNAUTHORIZED;
			case EmailAlreadyInUseException _, InsufficientStockException _, InvalidOrderStatusException _ ->
				HttpStatus.CONFLICT;
		};
	}

	/** The {@code errors} map has one message for each field, so that a form can show it next to the input. */
	private static ProblemDetail invalidFields(String detail, Map<String, String> messages) {
		ProblemDetail problem = Problems.of(HttpStatus.BAD_REQUEST, INVALID_FIELD, detail);
		problem.setProperty("errors", messages);
		return problem;
	}

	private static String messageOf(FieldError error) {
		return error.getField() + " " + error.getDefaultMessage();
	}

}
