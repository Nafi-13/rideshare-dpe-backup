package com.technonext.driver_priority_engine.common.exception;

import com.technonext.driver_priority_engine.common.constant.Constants;
import com.technonext.driver_priority_engine.common.enums.response.ErrorCategory;
import com.technonext.driver_priority_engine.common.enums.response.InternalResponseStatus;
import com.technonext.driver_priority_engine.model.common.ApiResponse;
import com.technonext.driver_priority_engine.model.common.ErrorResponse;
import com.technonext.driver_priority_engine.model.common.MetaData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.validation.FieldError;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> fieldErrors = new HashMap<>();
        
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            fieldErrors.put(fieldName, errorMessage);
        });
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.VALIDATION.name())
                .message(Constants.VALIDATION_ERROR_MESSAGE)
                .errors(fieldErrors)
                .meta(buildErrorMeta())
                .build();
        
        ApiResponse<Object> response = ApiResponse.builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(Constants.VALIDATION_ERROR_MESSAGE)
                .errors(errorResponse)
                .meta(buildErrorMeta())
                .build();
        
        log.warn("Validation error occurred: {}", fieldErrors);
        
        return ResponseEntity.badRequest().body(response);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArgumentException(
            IllegalArgumentException ex) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.BUSINESS.name())
                .message(ex.getMessage())
                .meta(buildErrorMeta())
                .build();
        
        ApiResponse<Object> response = ApiResponse.builder()
                .status(InternalResponseStatus.FAILED.name())
                .message(ex.getMessage())
                .errors(errorResponse)
                .meta(buildErrorMeta())
                .build();
        
        log.warn("Business rule violation: {}", ex.getMessage());
        
        return ResponseEntity.badRequest().body(response);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(ErrorCategory.TECHNICAL.name())
                .message(Constants.INTERNAL_ERROR_MESSAGE)
                .meta(buildErrorMeta())
                .build();
        
        ApiResponse<Object> response = ApiResponse.builder()
                .status(InternalResponseStatus.ERROR.name())
                .message(Constants.INTERNAL_ERROR_MESSAGE)
                .errors(errorResponse)
                .meta(buildErrorMeta())
                .build();
        
        log.error(Constants.LOG_RANKING_ERROR, ex);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    private MetaData buildErrorMeta() {
        return MetaData.builder()
                .timestamp(Instant.now().toString())
                .build();
    }
}
