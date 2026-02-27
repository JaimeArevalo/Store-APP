package com.store.inventory.controller;

import com.store.inventory.service.InventoryService;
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
public class InternalInventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/inventory/{productId}/available")
    public ResponseEntity<Map<String, Integer>> getAvailable(@PathVariable UUID productId) {
        try {
            var inv = inventoryService.getInventory(productId);
            return ResponseEntity.ok(Map.of("available", inv.getAvailable()));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("available", 0));
        }
    }
}
