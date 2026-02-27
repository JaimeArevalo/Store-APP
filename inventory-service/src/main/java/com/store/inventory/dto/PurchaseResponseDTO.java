package com.store.inventory.dto;

import com.store.inventory.domain.Purchase;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseResponseDTO {

    private UUID id;
    private UUID productId;
    private int quantity;
    private Purchase.PurchaseStatus status;
}
