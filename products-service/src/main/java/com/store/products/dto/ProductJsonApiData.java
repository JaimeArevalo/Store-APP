package com.store.products.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductJsonApiData {

    private UUID id;
    private String type;
    private Map<String, Object> attributes;

    public static ProductJsonApiData from(ProductResponseDTO dto) {
        return ProductJsonApiData.builder()
                .id(dto.getId())
                .type("products")
                .attributes(ProductJsonApiAttributes.toMap(dto))
                .build();
    }
}
