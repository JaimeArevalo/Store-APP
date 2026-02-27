package com.store.inventory.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.inventory.client.ProductsClient;
import com.store.inventory.domain.Inventory;
import com.store.inventory.domain.Purchase;
import com.store.inventory.dto.InventoryResponseDTO;
import com.store.inventory.dto.PurchaseRequestDTO;
import com.store.inventory.dto.PurchaseResponseDTO;
import com.store.inventory.exception.InsufficientStockException;
import com.store.inventory.exception.ProductNotFoundException;
import com.store.inventory.exception.ServiceUnavailableException;
import com.store.inventory.repository.InventoryRepository;
import com.store.inventory.repository.PurchaseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InventoryServiceImpl Unit Tests")
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private PurchaseRepository purchaseRepository;

    @Mock
    private ProductsClient productsClient;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private UUID productId;
    private UUID purchaseId;

    @BeforeEach
    void setUp() {
        productId  = UUID.randomUUID();
        purchaseId = UUID.randomUUID();
    }

    // ── getInventory ───────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getInventory")
    class GetInventory {

        @Test
        @DisplayName("returns inventory when it exists")
        void returnsInventoryWhenExists() {
            Inventory inv = buildInventory(productId, 50, 5);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inv));

            InventoryResponseDTO result = inventoryService.getInventory(productId);

            assertThat(result.getProductId()).isEqualTo(productId);
            assertThat(result.getAvailable()).isEqualTo(50);
            assertThat(result.getReserved()).isEqualTo(5);
        }

        @Test
        @DisplayName("returns zero inventory when product has no inventory record")
        void returnsZeroWhenNoRecord() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

            InventoryResponseDTO result = inventoryService.getInventory(productId);

            assertThat(result.getAvailable()).isZero();
            assertThat(result.getReserved()).isZero();
        }
    }

    // ── updateStock ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("updateStock")
    class UpdateStock {

        @Test
        @DisplayName("creates new inventory record when none exists")
        void createsNewRecord() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());
            Inventory saved = buildInventory(productId, 100, 0);
            when(inventoryRepository.save(any(Inventory.class))).thenReturn(saved);

            InventoryResponseDTO result = inventoryService.updateStock(productId, 100);

            assertThat(result.getAvailable()).isEqualTo(100);
            verify(inventoryRepository, times(2)).save(any(Inventory.class));
        }

        @Test
        @DisplayName("updates existing inventory record")
        void updatesExistingRecord() {
            Inventory existing = buildInventory(productId, 10, 0);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(existing));
            when(inventoryRepository.save(any(Inventory.class))).thenAnswer(inv -> inv.getArgument(0));

            InventoryResponseDTO result = inventoryService.updateStock(productId, 75);

            assertThat(result.getAvailable()).isEqualTo(75);
        }
    }

    // ── executePurchase ────────────────────────────────────────────────────────

    @Nested
    @DisplayName("executePurchase")
    class ExecutePurchase {

        @Test
        @DisplayName("throws IllegalArgumentException when idempotency key is null")
        void throwsWhenNoIdempotencyKey() {
            PurchaseRequestDTO req = buildRequest(productId, 5);
            assertThatThrownBy(() -> inventoryService.executePurchase(req, null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("throws IllegalArgumentException when idempotency key is blank")
        void throwsWhenBlankIdempotencyKey() {
            PurchaseRequestDTO req = buildRequest(productId, 5);
            assertThatThrownBy(() -> inventoryService.executePurchase(req, "   "))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("returns existing purchase when idempotency key already used (idempotent)")
        void returnsCachedPurchaseWhenAlreadyProcessed() throws Exception {
            String idempotencyKey = UUID.randomUUID().toString();
            PurchaseResponseDTO snapshot = PurchaseResponseDTO.builder()
                    .id(purchaseId)
                    .productId(productId)
                    .quantity(3)
                    .status(Purchase.PurchaseStatus.SUCCESS)
                    .build();
            String snapshotJson = objectMapper.writeValueAsString(snapshot);

            Purchase existing = Purchase.builder()
                    .id(purchaseId)
                    .idempotencyKey(idempotencyKey)
                    .productId(productId)
                    .quantity(3)
                    .status(Purchase.PurchaseStatus.SUCCESS)
                    .responseSnapshot(snapshotJson)
                    .createdAt(Instant.now())
                    .build();

            when(purchaseRepository.findByIdempotencyKey(idempotencyKey))
                    .thenReturn(Optional.of(existing));

            PurchaseResponseDTO result = inventoryService.executePurchase(buildRequest(productId, 3), idempotencyKey);

            assertThat(result.getId()).isEqualTo(purchaseId);
            assertThat(result.getQuantity()).isEqualTo(3);
            assertThat(result.getStatus()).isEqualTo(Purchase.PurchaseStatus.SUCCESS);
            verify(productsClient, never()).getProductById(any());
        }

        @Test
        @DisplayName("throws ProductNotFoundException when product does not exist")
        void throwsWhenProductNotFound() {
            String key = UUID.randomUUID().toString();
            when(purchaseRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
            doThrow(new ProductNotFoundException(productId))
                    .when(productsClient).getProductById(productId);

            assertThatThrownBy(() -> inventoryService.executePurchase(buildRequest(productId, 1), key))
                    .isInstanceOf(ProductNotFoundException.class);
        }

        @Test
        @DisplayName("throws ServiceUnavailableException when products service is down")
        void throwsWhenProductsServiceUnavailable() {
            String key = UUID.randomUUID().toString();
            when(purchaseRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
            doThrow(new ServiceUnavailableException("Service down"))
                    .when(productsClient).getProductById(productId);

            assertThatThrownBy(() -> inventoryService.executePurchase(buildRequest(productId, 1), key))
                    .isInstanceOf(ServiceUnavailableException.class);
        }

        @Test
        @DisplayName("throws InsufficientStockException when stock is too low")
        void throwsWhenInsufficientStock() {
            String key = UUID.randomUUID().toString();
            when(purchaseRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
            when(productsClient.getProductById(productId))
                    .thenReturn(new ProductsClient.ProductInfo(productId, "SKU-001", "Product A"));

            Inventory inv = buildInventory(productId, 2, 0);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inv));

            assertThatThrownBy(() -> inventoryService.executePurchase(buildRequest(productId, 5), key))
                    .isInstanceOf(InsufficientStockException.class)
                    .extracting("available", "requested")
                    .containsExactly(2, 5);
        }

        @Test
        @DisplayName("succeeds and decrements inventory when stock is sufficient")
        void succeedsWhenStockSufficient() {
            String key = UUID.randomUUID().toString();
            when(purchaseRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
            when(productsClient.getProductById(productId))
                    .thenReturn(new ProductsClient.ProductInfo(productId, "SKU-001", "Product A"));

            Inventory inv = buildInventory(productId, 10, 0);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(inv));
            when(inventoryRepository.save(any(Inventory.class))).thenAnswer(i -> i.getArgument(0));

            Purchase savedPurchase = Purchase.builder()
                    .id(purchaseId).productId(productId).quantity(3)
                    .status(Purchase.PurchaseStatus.SUCCESS).createdAt(Instant.now())
                    .responseSnapshot("{}").idempotencyKey(key)
                    .build();
            when(purchaseRepository.save(any(Purchase.class))).thenReturn(savedPurchase);

            PurchaseResponseDTO result = inventoryService.executePurchase(buildRequest(productId, 3), key);

            assertThat(result.getStatus()).isEqualTo(Purchase.PurchaseStatus.SUCCESS);
            assertThat(result.getQuantity()).isEqualTo(3);
            assertThat(inv.getAvailable()).isEqualTo(7);
            verify(inventoryRepository).save(inv);
        }

        @Test
        @DisplayName("throws InsufficientStockException when inventory record does not exist (zero stock)")
        void throwsWhenNoInventoryRecord() {
            String key = UUID.randomUUID().toString();
            when(purchaseRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
            when(productsClient.getProductById(productId))
                    .thenReturn(new ProductsClient.ProductInfo(productId, "SKU-001", "Product A"));

            Inventory emptyInv = buildInventory(productId, 0, 0);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(emptyInv));

            assertThatThrownBy(() -> inventoryService.executePurchase(buildRequest(productId, 1), key))
                    .isInstanceOf(InsufficientStockException.class);
        }
    }

    // ── getPurchase ────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("getPurchase")
    class GetPurchase {

        @Test
        @DisplayName("returns purchase when it exists")
        void returnsPurchaseWhenExists() {
            Purchase purchase = Purchase.builder()
                    .id(purchaseId).productId(productId).quantity(2)
                    .status(Purchase.PurchaseStatus.SUCCESS).createdAt(Instant.now())
                    .build();
            when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.of(purchase));

            PurchaseResponseDTO result = inventoryService.getPurchase(purchaseId);

            assertThat(result.getId()).isEqualTo(purchaseId);
            assertThat(result.getStatus()).isEqualTo(Purchase.PurchaseStatus.SUCCESS);
        }

        @Test
        @DisplayName("throws exception when purchase not found")
        void throwsWhenNotFound() {
            when(purchaseRepository.findById(purchaseId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> inventoryService.getPurchase(purchaseId))
                    .isInstanceOf(RuntimeException.class);
        }
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    private static Inventory buildInventory(UUID productId, int available, int reserved) {
        return Inventory.builder()
                .id(UUID.randomUUID())
                .productId(productId)
                .available(available)
                .reserved(reserved)
                .version(0L)
                .updatedAt(Instant.now())
                .build();
    }

    private static PurchaseRequestDTO buildRequest(UUID productId, int quantity) {
        return PurchaseRequestDTO.builder().productId(productId).quantity(quantity).build();
    }
}
