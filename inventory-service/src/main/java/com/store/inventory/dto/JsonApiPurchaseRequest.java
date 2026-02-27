package com.store.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class JsonApiPurchaseRequest {

    private DataWrapper data;

    @Data
    public static class DataWrapper {
        private String type;
        private Attributes attributes;
    }

    @Data
    public static class Attributes {
        @JsonProperty("productId")
        private java.util.UUID productId;
        private int quantity;
    }

    public PurchaseRequestDTO toPurchaseRequestDTO() {
        if (data == null || data.getAttributes() == null) {
            throw new IllegalArgumentException("Invalid request: data.attributes required");
        }
        return PurchaseRequestDTO.builder()
                .productId(data.getAttributes().getProductId())
                .quantity(data.getAttributes().getQuantity())
                .build();
    }
}
