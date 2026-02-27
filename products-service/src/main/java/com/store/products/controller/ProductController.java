package com.store.products.controller;

import com.store.products.domain.Product;
import com.store.products.dto.*;
import com.store.products.service.ProductService;
import com.store.products.service.ProductServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "List products", description = "List products with pagination, filters and search")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MapResponse> list(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Status filter") @RequestParam(required = false) Product.ProductStatus status,
            @Parameter(description = "Search in sku and name") @RequestParam(required = false) String search,
            @Parameter(description = "Sort: price_asc, price_desc, created_at_asc, created_at_desc") @RequestParam(required = false) String sort) {
        size = Math.min(Math.max(size, 1), 100);
        Pageable pageable = ProductServiceImpl.createPageable(page, size, sort);
        PageResponseDTO<ProductResponseDTO> result = productService.findAll(status, search, pageable);

        List<ProductJsonApiData> dataList = result.getData().stream()
                .map(ProductJsonApiData::from)
                .collect(Collectors.toList());

        return ResponseEntity.ok(MapResponse.builder()
                .data(dataList)
                .meta(result.getMeta())
                .links(result.getLinks())
                .build());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MapResponse> getById(@PathVariable UUID id) {
        ProductResponseDTO dto = productService.findById(id);
        return ResponseEntity.ok(MapResponse.builder()
                .data(ProductJsonApiData.from(dto))
                .build());
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU (internal use)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MapResponse> getBySku(@PathVariable String sku) {
        ProductResponseDTO dto = productService.findBySku(sku);
        return ResponseEntity.ok(MapResponse.builder()
                .data(ProductJsonApiData.from(dto))
                .build());
    }

    @PostMapping
    @Operation(summary = "Create product")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created"),
            @ApiResponse(responseCode = "409", description = "SKU conflict"),
            @ApiResponse(responseCode = "422", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MapResponse> create(@Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO dto = productService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(MapResponse.builder()
                .data(ProductJsonApiData.from(dto))
                .build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "SKU conflict"),
            @ApiResponse(responseCode = "422", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<MapResponse> update(@PathVariable UUID id, @Valid @RequestBody ProductRequestDTO request) {
        ProductResponseDTO dto = productService.update(id, request);
        return ResponseEntity.ok(MapResponse.builder()
                .data(ProductJsonApiData.from(dto))
                .build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Deleted"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "409", description = "Product has inventory"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class MapResponse {
        private Object data;
        private PageResponseDTO.PageMeta meta;
        private PageResponseDTO.PageLinks links;
    }
}
