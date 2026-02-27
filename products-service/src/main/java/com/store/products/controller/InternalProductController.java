package com.store.products.controller;

import com.store.products.dto.ProductResponseDTO;
import com.store.products.dto.ProductJsonApiData;
import com.store.products.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
@Tag(name = "Internal", description = "Internal API (API Key required)")
public class InternalProductController {

    private final ProductService productService;

    @GetMapping("/products/{sku}")
    @Operation(summary = "Get product by SKU (internal)")
    public ResponseEntity<Map<String, Object>> getBySku(@PathVariable String sku) {
        ProductResponseDTO dto = productService.findBySku(sku);
        return ResponseEntity.ok(Map.of(
                "data", ProductJsonApiData.from(dto)
        ));
    }

    @GetMapping("/products/id/{id}")
    @Operation(summary = "Get product by ID (internal)")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable UUID id) {
        ProductResponseDTO dto = productService.findById(id);
        return ResponseEntity.ok(Map.of(
                "data", ProductJsonApiData.from(dto)
        ));
    }
}
