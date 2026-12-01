package com.fooddash.web;

import com.fooddash.service.DuplicateRestaurantNameException;
import com.fooddash.service.InvalidCredentialsException;
import com.fooddash.service.OrderRuleException;
import com.fooddash.service.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidCredentials(InvalidCredentialsException exception) {
        return errorResponse(HttpStatus.UNAUTHORIZED, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        error -> error.getField(),
                        error -> error.getDefaultMessage(),
                        (firstMessage, ignored) -> firstMessage,
                        LinkedHashMap::new));
        return errorResponse(HttpStatus.BAD_REQUEST, "Check the highlighted fields.", fieldErrors);
    }

    @ExceptionHandler(DuplicateRestaurantNameException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicateName(DuplicateRestaurantNameException exception) {
        return errorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                Map.of("name", "A restaurant with this name already exists."));
    }

    @ExceptionHandler(OrderRuleException.class)
    public ResponseEntity<Map<String, Object>> handleOrderRule(OrderRuleException exception) {
        return errorResponse(HttpStatus.CONFLICT, exception.getMessage(), Map.of("order", exception.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException exception) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
    }

    private ResponseEntity<Map<String, Object>> errorResponse(
            HttpStatus status, String message, Map<String, String> fieldErrors) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        body.put("fieldErrors", fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}