package com.store.inventory.controller;

import com.store.inventory.dto.InventoryResponseDTO;
import com.store.inventory.dto.JsonApiPurchaseRequest;
import com.store.inventory.dto.PurchaseResponseDTO;
import com.store.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Inventory and purchase endpoints")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/inventory/{productId}")
    @Operation(summary = "Get inventory for product")
    public ResponseEntity<Map<String, Object>> getInventory(@PathVariable UUID productId) {
        InventoryResponseDTO dto = inventoryService.getInventory(productId);
        return ResponseEntity.ok(Map.of(
                "data", Map.of(
                        "type", "inventory",
                        "attributes", Map.of(
                                "productId", dto.getProductId(),
                                "available", dto.getAvailable(),
                                "reserved", dto.getReserved()
                        )
                )
        ));
    }

    @PutMapping("/inventory/{productId}")
    @Operation(summary = "Update stock (admin)")
    public ResponseEntity<Map<String, Object>> updateStock(
            @PathVariable UUID productId,
            @RequestBody Map<String, Integer> body) {
        int available = body.getOrDefault("available", 0);
        InventoryResponseDTO dto = inventoryService.updateStock(productId, available);
        return ResponseEntity.ok(Map.of(
                "data", Map.of(
                        "type", "inventory",
                        "attributes", Map.of(
                                "productId", dto.getProductId(),
                                "available", dto.getAvailable(),
                                "reserved", dto.getReserved()
                        )
                )
        ));
    }

    @PostMapping("/purchases")
    @Operation(summary = "Execute purchase")
    public ResponseEntity<Map<String, Object>> createPurchase(
            @Valid @RequestBody JsonApiPurchaseRequest request,
            @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        PurchaseResponseDTO dto = inventoryService.executePurchase(request.toPurchaseRequestDTO(), idempotencyKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "data", Map.of(
                        "type", "purchases",
                        "id", dto.getId() != null ? dto.getId() : java.util.UUID.randomUUID(),
                        "attributes", Map.of(
                                "productId", dto.getProductId(),
                                "quantity", dto.getQuantity(),
                                "status", dto.getStatus().name()
                        )
                )
        ));
    }

    @GetMapping("/purchases/{id}")
    @Operation(summary = "Get purchase status")
    public ResponseEntity<Map<String, Object>> getPurchase(@PathVariable UUID id) {
        PurchaseResponseDTO dto = inventoryService.getPurchase(id);
        return ResponseEntity.ok(Map.of(
                "data", Map.of(
                        "type", "purchases",
                        "id", dto.getId(),
                        "attributes", Map.of(
                                "productId", dto.getProductId(),
                                "quantity", dto.getQuantity(),
                                "status", dto.getStatus().name()
                        )
                )
        ));
    }
}
