package com.store.inventory.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<String> handleInventoryNotFound(InventoryNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(toJsonApiError("404", "INVENTORY_NOT_FOUND", "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<String> handleProductNotFound(ProductNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(toJsonApiError("404", "PRODUCT_NOT_FOUND", "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<String> handleServiceUnavailable(ServiceUnavailableException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(toJsonApiError("503", "DEPENDENCY_UNAVAILABLE", "Service Unavailable",
                        "Products service is currently unavailable. Please try again later.",
                        Map.of("correlationId", MDC.get("correlationId") != null ? MDC.get("correlationId") : "",
                                "service", "products-service")));
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<String> handleInsufficientStock(InsufficientStockException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(toJsonApiError("409", "INSUFFICIENT_STOCK", "Conflict",
                        "Stock insuficiente. Disponible: " + ex.getAvailable() + " unidades"));
    }

    @ExceptionHandler(com.store.inventory.exception.PurchaseNotFoundException.class)
    public ResponseEntity<String> handlePurchaseNotFound(com.store.inventory.exception.PurchaseNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(toJsonApiError("404", "PURCHASE_NOT_FOUND", "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(toJsonApiError("400", "BAD_REQUEST", "Bad Request", ex.getMessage()));
    }

    private String toJsonApiError(String status, String code, String title, String detail) {
        return toJsonApiError(status, code, title, detail, null);
    }

    private String toJsonApiError(String status, String code, String title, String detail, Map<String, Object> meta) {
        try {
            java.util.Map<String, Object> errorItem = new java.util.HashMap<>();
            errorItem.put("status", status);
            errorItem.put("code", code);
            errorItem.put("title", title);
            errorItem.put("detail", detail);
            if (meta != null) errorItem.put("meta", meta);
            return new ObjectMapper().writeValueAsString(Map.of("errors", List.of(errorItem)));
        } catch (Exception e) {
            return "{\"errors\":[{\"status\":\"500\",\"detail\":\"Internal error\"}]}";
        }
    }
}
