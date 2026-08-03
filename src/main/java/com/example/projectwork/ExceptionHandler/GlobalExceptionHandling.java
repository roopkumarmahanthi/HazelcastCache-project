package com.example.projectwork.ExceptionHandler;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolationException;

/* Global exception handler for the entire application.
 * @ControllerAdvice intercepts exceptions thrown by any controller
 * and maps them to appropriate HTTP responses using @ExceptionHandler methods.
 * Centralizes error handling logic, avoiding repetitive try-catch blocks in controllers. 
 */
@ControllerAdvice
public class GlobalExceptionHandling {

	/* Handles AlreadyExistsException thrown when a duplicate employee record is detected.
     * Builds an ErrorResponseDTO with the request path, HTTP 409 CONFLICT status,
     * the exception message, and the current timestamp.
     * Returns a ResponseEntity with HTTP status 409 CONFLICT. 
     */
	@ExceptionHandler(value = AlreadyExistsException.class)
	public ResponseEntity<ErrorResponseDTO> employeeExists(AlreadyExistsException exception,WebRequest request){
		ErrorResponseDTO error=new ErrorResponseDTO(
				request.getDescription(false),
				HttpStatus.CONFLICT,
				exception.getMessage(),
				LocalDateTime.now());
		return ResponseEntity
				.status(HttpStatus.CONFLICT)
				.body(error);
	}
	
    /* Handles NotFoundException thrown when a requested employee record does not exist.
     * Builds an ErrorResponseDTO with the request path, HTTP 404 NOT FOUND status,
     * the exception message, and the current timestamp.
     * Returns a ResponseEntity with HTTP status 404 NOT FOUND. 
     */
	@ExceptionHandler(value = NotFoundException.class)
	public ResponseEntity<ErrorResponseDTO> employeeNotFound(NotFoundException exception,WebRequest request){
		ErrorResponseDTO error=new ErrorResponseDTO(
				request.getDescription(false),
				HttpStatus.NOT_FOUND,
				exception.getMessage(),
				LocalDateTime.now());
		return ResponseEntity
				.status(HttpStatus.NOT_FOUND)
				.body(error);
	}
	
	/* Handles MethodArgumentNotValidException thrown when @Valid annotation
     * fails validation on a request body (e.g., @NotNull, @Size, @Email constraints).
     * Extracts the first field-level validation error message from the binding result.
     * Returns a ResponseEntity with HTTP status 400 BAD REQUEST. 
     */
	@ExceptionHandler(value = MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDTO> inValidArgguments(MethodArgumentNotValidException exception,WebRequest request){
		ErrorResponseDTO error=new ErrorResponseDTO(
				request.getDescription(false), 
				HttpStatus.BAD_REQUEST,
				exception.getBindingResult().getFieldError().getDefaultMessage(),
				LocalDateTime.now());
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(error);
	}
	
	/* Handles ConstraintViolationException thrown when bean validation constraints
     * are violated on method parameters or path variables (e.g., @Min, @NotBlank on @RequestParam).
     * Extracts the message from the first constraint violation in the exception.
     * Returns a ResponseEntity with HTTP status 400 BAD REQUEST. 
     */
	@ExceptionHandler(value = ConstraintViolationException.class)
	public ResponseEntity<ErrorResponseDTO> inValidArgguments(ConstraintViolationException exception,WebRequest request){
		ErrorResponseDTO error=new ErrorResponseDTO(
				request.getDescription(false),
				HttpStatus.BAD_REQUEST,
				exception.getConstraintViolations().iterator().next().getMessage(),
				LocalDateTime.now());
		return ResponseEntity
				.status(HttpStatus.BAD_REQUEST)
				.body(error);
	}
}
