package com.store.products.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductJsonApiAttributes {

    private String sku;
    private String name;
    private BigDecimal price;
    private String status;
    @JsonProperty("createdAt")
    private Instant createdAt;
    @JsonProperty("updatedAt")
    private Instant updatedAt;

    public static Map<String, Object> toMap(ProductResponseDTO dto) {
        return Map.of(
                "sku", dto.getSku(),
                "name", dto.getName(),
                "price", dto.getPrice(),
                "status", dto.getStatus().name(),
                "createdAt", dto.getCreatedAt(),
                "updatedAt", dto.getUpdatedAt()
        );
    }
}
