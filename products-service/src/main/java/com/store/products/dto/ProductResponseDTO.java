package com.store.products.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {

    private UUID id;
    private String sku;
    private String name;
    private BigDecimal price;
    private ProductRequestDTO.ProductStatus status;
    private Instant createdAt;
    private Instant updatedAt;
}
