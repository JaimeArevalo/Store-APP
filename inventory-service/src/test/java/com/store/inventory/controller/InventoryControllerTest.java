package com.store.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.inventory.config.TestSecurityConfig;
import com.store.inventory.domain.Purchase;
import com.store.inventory.dto.InventoryResponseDTO;
import com.store.inventory.dto.PurchaseResponseDTO;
import com.store.inventory.exception.InsufficientStockException;
import com.store.inventory.exception.ProductNotFoundException;
import com.store.inventory.exception.ServiceUnavailableException;
import com.store.inventory.service.InventoryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryController.class)
@Import(TestSecurityConfig.class)
@ActiveProfiles("test")
@DisplayName("InventoryController Tests")
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private InventoryService inventoryService;

    private final UUID productId = UUID.randomUUID();
    private final UUID purchaseId = UUID.randomUUID();

    // ── GET /inventory/{productId} ─────────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/v1/inventory/{productId}")
    class GetInventory {

        @Test
        @DisplayName("returns 200 with inventory data")
        void returns200WithData() throws Exception {
            InventoryResponseDTO dto = InventoryResponseDTO.builder()
                    .productId(productId).available(25).reserved(5).build();
            when(inventoryService.getInventory(productId)).thenReturn(dto);

            mockMvc.perform(get("/api/v1/inventory/{id}", productId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.attributes.available").value(25))
                    .andExpect(jsonPath("$.data.attributes.reserved").value(5))
                    .andExpect(jsonPath("$.data.type").value("inventory"));
        }

        @Test
        @DisplayName("returns 200 with zero inventory when no record")
        void returns200WithZeroInventory() throws Exception {
            InventoryResponseDTO dto = InventoryResponseDTO.builder()
                    .productId(productId).available(0).reserved(0).build();
            when(inventoryService.getInventory(productId)).thenReturn(dto);

            mockMvc.perform(get("/api/v1/inventory/{id}", productId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.attributes.available").value(0));
        }
    }

    // ── PUT /inventory/{productId} ─────────────────────────────────────────────

    @Nested
    @DisplayName("PUT /api/v1/inventory/{productId}")
    class UpdateStock {

        @Test
        @DisplayName("returns 200 when stock updated successfully")
        void returns200WhenUpdated() throws Exception {
            InventoryResponseDTO dto = InventoryResponseDTO.builder()
                    .productId(productId).available(100).reserved(0).build();
            when(inventoryService.updateStock(eq(productId), eq(100))).thenReturn(dto);

            mockMvc.perform(put("/api/v1/inventory/{id}", productId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("available", 100))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.attributes.available").value(100));
        }
    }

    // ── POST /purchases ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("POST /api/v1/purchases")
    class CreatePurchase {

        @Test
        @DisplayName("returns 201 when purchase succeeds")
        void returns201WhenSuccess() throws Exception {
            String idempotencyKey = UUID.randomUUID().toString();
            PurchaseResponseDTO dto = PurchaseResponseDTO.builder()
                    .id(purchaseId).productId(productId).quantity(3)
                    .status(Purchase.PurchaseStatus.SUCCESS).build();
            when(inventoryService.executePurchase(any(), eq(idempotencyKey))).thenReturn(dto);

            String body = objectMapper.writeValueAsString(Map.of(
                    "data", Map.of(
                            "type", "purchases",
                            "attributes", Map.of("productId", productId.toString(), "quantity", 3)
                    )
            ));

            mockMvc.perform(post("/api/v1/purchases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Idempotency-Key", idempotencyKey)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.attributes.status").value("SUCCESS"))
                    .andExpect(jsonPath("$.data.attributes.quantity").value(3));
        }

        @Test
        @DisplayName("returns 400 when Idempotency-Key header is missing")
        void returns400WhenNoIdempotencyKey() throws Exception {
            String body = objectMapper.writeValueAsString(Map.of(
                    "data", Map.of(
                            "type", "purchases",
                            "attributes", Map.of("productId", productId.toString(), "quantity", 3)
                    )
            ));

            mockMvc.perform(post("/api/v1/purchases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("returns 409 when stock is insufficient")
        void returns409WhenInsufficientStock() throws Exception {
            String key = UUID.randomUUID().toString();
            when(inventoryService.executePurchase(any(), eq(key)))
                    .thenThrow(new InsufficientStockException(productId, 2, 5));

            String body = objectMapper.writeValueAsString(Map.of(
                    "data", Map.of(
                            "type", "purchases",
                            "attributes", Map.of("productId", productId.toString(), "quantity", 5)
                    )
            ));

            mockMvc.perform(post("/api/v1/purchases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Idempotency-Key", key)
                            .content(body))
                    .andExpect(status().isConflict());
        }

        @Test
        @DisplayName("returns 404 when product not found")
        void returns404WhenProductNotFound() throws Exception {
            String key = UUID.randomUUID().toString();
            when(inventoryService.executePurchase(any(), eq(key)))
                    .thenThrow(new ProductNotFoundException(productId));

            String body = objectMapper.writeValueAsString(Map.of(
                    "data", Map.of(
                            "type", "purchases",
                            "attributes", Map.of("productId", productId.toString(), "quantity", 1)
                    )
            ));

            mockMvc.perform(post("/api/v1/purchases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Idempotency-Key", key)
                            .content(body))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("returns 503 when products service is unavailable")
        void returns503WhenServiceUnavailable() throws Exception {
            String key = UUID.randomUUID().toString();
            when(inventoryService.executePurchase(any(), eq(key)))
                    .thenThrow(new ServiceUnavailableException("Products service is down"));

            String body = objectMapper.writeValueAsString(Map.of(
                    "data", Map.of(
                            "type", "purchases",
                            "attributes", Map.of("productId", productId.toString(), "quantity", 1)
                    )
            ));

            mockMvc.perform(post("/api/v1/purchases")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Idempotency-Key", key)
                            .content(body))
                    .andExpect(status().isServiceUnavailable());
        }
    }

    // ── GET /purchases/{id} ────────────────────────────────────────────────────

    @Nested
    @DisplayName("GET /api/v1/purchases/{id}")
    class GetPurchase {

        @Test
        @DisplayName("returns 200 with purchase data")
        void returns200WithData() throws Exception {
            PurchaseResponseDTO dto = PurchaseResponseDTO.builder()
                    .id(purchaseId).productId(productId).quantity(2)
                    .status(Purchase.PurchaseStatus.SUCCESS).build();
            when(inventoryService.getPurchase(purchaseId)).thenReturn(dto);

            mockMvc.perform(get("/api/v1/purchases/{id}", purchaseId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(purchaseId.toString()))
                    .andExpect(jsonPath("$.data.attributes.quantity").value(2));
        }
    }
}
