
package com.eventbooking.exceptions;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authorization.AuthorizationDeniedException;
@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(AuthorizationDeniedException.class)
	public ResponseEntity<Map<String, String>> handleAuthorizationDeniedException(
	        AuthorizationDeniedException exception) {

	    return buildResponse(
	            HttpStatus.FORBIDDEN,
	            "You do not have permission to access this resource."
	    );
	}

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgumentException(
            IllegalArgumentException exception) {

        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> handleIllegalStateException(
            IllegalStateException exception) {

        return buildResponse(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpectedException(
            Exception exception) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong. Please try again later."
        );
    }

    private ResponseEntity<Map<String, String>> buildResponse(
            HttpStatus status, String message) {

        return ResponseEntity
                .status(status)
                .body(Map.of("message", message));
    }
}
