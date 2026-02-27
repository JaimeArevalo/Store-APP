package com.store.products.exception;

import com.store.products.dto.JsonApiError;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<JsonApiError> handleProductNotFound(ProductNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("404")
                                .code("PRODUCT_NOT_FOUND")
                                .title("Not Found")
                                .detail(ex.getMessage())
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(SkuConflictException.class)
    public ResponseEntity<JsonApiError> handleSkuConflict(SkuConflictException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("409")
                                .code("PRODUCT_SKU_CONFLICT")
                                .title("Conflict")
                                .detail(ex.getMessage())
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(ProductWithInventoryException.class)
    public ResponseEntity<JsonApiError> handleProductWithInventory(ProductWithInventoryException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("409")
                                .code("PRODUCT_HAS_INVENTORY")
                                .title("Conflict")
                                .detail(ex.getMessage())
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<JsonApiError> handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("422")
                                .code("VALIDATION_ERROR")
                                .title("Unprocessable Entity")
                                .detail(detail)
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<JsonApiError> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("422")
                                .code("INVALID_INPUT")
                                .title("Unprocessable Entity")
                                .detail(ex.getMessage())
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<JsonApiError> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("401")
                                .code("INVALID_CREDENTIALS")
                                .title("Unauthorized")
                                .detail("Invalid username or password")
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<JsonApiError> handleGeneric(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(JsonApiError.builder()
                        .errors(List.of(JsonApiError.ErrorItem.builder()
                                .status("500")
                                .code("INTERNAL_ERROR")
                                .title("Internal Server Error")
                                .detail("An unexpected error occurred")
                                .meta(buildMeta())
                                .build()))
                        .build());
    }

    private java.util.Map<String, Object> buildMeta() {
        String correlationId = MDC.get("correlationId");
        if (correlationId != null) {
            return java.util.Map.of("correlationId", correlationId);
        }
        return java.util.Map.of();
    }
}
