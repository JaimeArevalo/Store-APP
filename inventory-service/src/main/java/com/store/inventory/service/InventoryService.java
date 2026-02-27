package com.store.inventory.service;

import com.store.inventory.dto.InventoryResponseDTO;
import com.store.inventory.dto.PurchaseRequestDTO;
import com.store.inventory.dto.PurchaseResponseDTO;

import java.util.UUID;

public interface InventoryService {

    InventoryResponseDTO getInventory(UUID productId);

    InventoryResponseDTO updateStock(UUID productId, int available);

    PurchaseResponseDTO executePurchase(PurchaseRequestDTO request, String idempotencyKey);

    PurchaseResponseDTO getPurchase(UUID purchaseId);
}
