package com.technonext.driver_priority_engine.common.exception;

import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.common.enums.response.ErrorCategory;
import com.technonext.driver_priority_engine.model.common.ApiResponse;
import com.technonext.driver_priority_engine.model.common.ErrorResponse;
import com.technonext.driver_priority_engine.util.ApiResponseUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fieldError -> fieldError.getDefaultMessage() != null ? fieldError.getDefaultMessage() : "Invalid value",
                        (existing, replacement) -> existing // Keep first error if duplicate fields
                ));

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.VALIDATION.name())
                .message(Constants.VALIDATION_ERROR_MESSAGE)
                .errorKey("VALIDATION_ERROR")
                .path(request.getRequestURI())
                .errors(fieldErrors)
                .build();

        ApiResponse<Object> response = ApiResponseUtil.failure(
                Constants.VALIDATION_ERROR_MESSAGE,
                null,
                errorResponse
        );

        log.warn("Validation error on path {}: {}", request.getRequestURI(), fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleJsonParseException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        String message = "Invalid JSON format or malformed request body";

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.VALIDATION.name())
                .message(message)
                .errorKey("JSON_PARSE_ERROR")
                .path(request.getRequestURI())
                .build();

        ApiResponse<Object> response = ApiResponseUtil.failure(
                message,
                null,
                errorResponse
        );

        log.warn("JSON parsing error on path {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraintViolationException(
            ConstraintViolationException ex, HttpServletRequest request) {

        Map<String, String> fieldErrors = new HashMap<>();

        ex.getConstraintViolations().forEach(violation -> {
            String fieldName = violation.getPropertyPath().toString();
            String errorMessage = violation.getMessage();
            fieldErrors.put(fieldName, errorMessage);
        });

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.VALIDATION.name())
                .message(Constants.VALIDATION_ERROR_MESSAGE)
                .errorKey("CONSTRAINT_VIOLATION")
                .path(request.getRequestURI())
                .errors(fieldErrors)
                .build();

        ApiResponse<Object> response = ApiResponseUtil.failure(
                Constants.VALIDATION_ERROR_MESSAGE,
                null,
                errorResponse
        );

        log.warn("Constraint violation on path {}: {}", request.getRequestURI(), fieldErrors);

        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.BUSINESS.name())
                .message(ex.getMessage())
                .errorKey("ILLEGAL_ARGUMENT")
                .path(request.getRequestURI())
                .build();

        ApiResponse<Object> response = ApiResponseUtil.failure(
                ex.getMessage(),
                null,
                errorResponse
        );

        log.warn("Business rule violation on path {}: {}", request.getRequestURI(), ex.getMessage());

        return ResponseEntity.badRequest().body(response);
    }

    // Add BadRequestAlertException if you want to use it
    @ExceptionHandler(BadRequestAlertException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadRequestAlertException(
            BadRequestAlertException ex, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.BUSINESS.name())
                .message(ex.getMessage())
                .errorKey(ex.getErrorKey())
                .path(request.getRequestURI())
                .entityName(ex.getEntityName())
                .build();

        ApiResponse<Object> response = ApiResponseUtil.failure(
                ex.getMessage(),
                null,
                errorResponse
        );

        log.warn("Bad request alert on path {} | Entity: {} | Key: {}",
                request.getRequestURI(), ex.getEntityName(), ex.getErrorKey());

        return ResponseEntity.status(ex.getStatus()).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex, HttpServletRequest request) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.TECHNICAL.name())
                .message(Constants.INTERNAL_ERROR_MESSAGE)
                .errorKey("INTERNAL_SERVER_ERROR")
                .path(request.getRequestURI())
                .build();

        ApiResponse<Object> response = ApiResponseUtil.error(
                Constants.INTERNAL_ERROR_MESSAGE,
                null,
                errorResponse
        );

        log.error("Unexpected error on path {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}