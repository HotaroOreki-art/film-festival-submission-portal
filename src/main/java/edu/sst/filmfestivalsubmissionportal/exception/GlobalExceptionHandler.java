package edu.sst.filmfestivalsubmissionportal.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(FilmmakerProfileNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleFilmmakerProfileNotFound(FilmmakerProfileNotFoundException ex,
			HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(FilmEntryNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleFilmEntryNotFound(FilmEntryNotFoundException ex,
			HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(DuplicateFilmmakerProfileEmailException.class)
	public ResponseEntity<ErrorResponse> handleDuplicateFilmmakerProfileEmail(DuplicateFilmmakerProfileEmailException ex,
			HttpServletRequest request) {
		return error(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(InvalidRequestException.class)
	public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException ex, HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleBodyValidation(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
			errors.put(fieldError.getField(), fieldError.getDefaultMessage());
		}
		ex.getBindingResult().getGlobalErrors()
				.forEach(globalError -> errors.put(globalError.getObjectName(), globalError.getDefaultMessage()));
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({ ConstraintViolationException.class, HandlerMethodValidationException.class })
	public ResponseEntity<ErrorResponse> handleParameterValidation(Exception ex, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		if (ex instanceof ConstraintViolationException constraintViolationException) {
			for (ConstraintViolation<?> violation : constraintViolationException.getConstraintViolations()) {
				errors.put(lastPath(violation.getPropertyPath().toString()), violation.getMessage());
			}
		} else if (ex instanceof HandlerMethodValidationException handlerMethodValidationException) {
			handlerMethodValidationException.getParameterValidationResults().forEach(result -> {
				String name = result.getMethodParameter().getParameterName();
				result.getResolvableErrors()
						.forEach(resolvableError -> errors.put(name, resolvableError.getDefaultMessage()));
			});
		}
		return error(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
	}

	@ExceptionHandler({
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class,
			MissingServletRequestParameterException.class
	})
	public ResponseEntity<ErrorResponse> handleMalformedRequest(Exception ex, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
			errors.put(mismatch.getName(), "has an invalid value");
		} else if (ex instanceof MissingServletRequestParameterException missing) {
			errors.put(missing.getParameterName(), "is required");
		}
		return error(HttpStatus.BAD_REQUEST, "Malformed request", request, errors);
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
			HttpServletRequest request) {
		return error(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex,
			HttpServletRequest request) {
		return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage(), request, Map.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> catchAll(Exception ex, HttpServletRequest request) {
		log.error("Unexpected error on {}", request.getRequestURI(), ex);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
	}

	private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, HttpServletRequest request,
			Map<String, String> errors) {
		return ResponseEntity.status(status)
				.body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
	}

	private String lastPath(String path) {
		int index = path.lastIndexOf('.');
		return index >= 0 ? path.substring(index + 1) : path;
	}
}
