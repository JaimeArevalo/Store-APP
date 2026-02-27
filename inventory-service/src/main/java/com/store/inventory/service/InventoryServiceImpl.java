package com.store.inventory.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.inventory.domain.Inventory;
import com.store.inventory.domain.Purchase;
import com.store.inventory.dto.InventoryResponseDTO;
import com.store.inventory.dto.PurchaseRequestDTO;
import com.store.inventory.dto.PurchaseResponseDTO;
import com.store.inventory.exception.InsufficientStockException;
import com.store.inventory.exception.ProductNotFoundException;
import com.store.inventory.exception.ServiceUnavailableException;
import com.store.inventory.client.ProductsClient;
import com.store.inventory.repository.InventoryRepository;
import com.store.inventory.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductsClient productsClient;
    private final ObjectMapper objectMapper;

    private static final int MAX_RETRIES = 3;

    @Override
    @Transactional(readOnly = true)
    public InventoryResponseDTO getInventory(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .map(inv -> InventoryResponseDTO.builder()
                        .productId(inv.getProductId())
                        .available(inv.getAvailable())
                        .reserved(inv.getReserved())
                        .build())
                .orElse(InventoryResponseDTO.builder()
                        .productId(productId)
                        .available(0)
                        .reserved(0)
                        .build());
    }

    @Override
    @Transactional
    public InventoryResponseDTO updateStock(UUID productId, int available) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseGet(() -> {
                    Inventory newInv = Inventory.builder()
                            .productId(productId)
                            .available(available)
                            .reserved(0)
                            .version(0L)
                            .updatedAt(java.time.Instant.now())
                            .build();
                    return inventoryRepository.save(newInv);
                });
        inv.setAvailable(available);
        inv = inventoryRepository.save(inv);
        return InventoryResponseDTO.builder()
                .productId(inv.getProductId())
                .available(inv.getAvailable())
                .reserved(inv.getReserved())
                .build();
    }

    @Override
    @Transactional
    public PurchaseResponseDTO executePurchase(PurchaseRequestDTO request, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency-Key header is required");
        }

        Optional<Purchase> existing = purchaseRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            Purchase p = existing.get();
            try {
                PurchaseResponseDTO dto = objectMapper.readValue(p.getResponseSnapshot(), PurchaseResponseDTO.class);
                if (dto.getId() == null) dto.setId(p.getId());
                return dto;
            } catch (Exception e) {
                return PurchaseResponseDTO.builder()
                        .id(p.getId())
                        .productId(p.getProductId())
                        .quantity(p.getQuantity())
                        .status(p.getStatus())
                        .build();
            }
        }

        try {
            productsClient.getProductById(request.getProductId());
        } catch (ProductNotFoundException e) {
            throw e;
        } catch (ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("Products service is currently unavailable. Please try again later.");
        }

        int retries = 0;

        while (retries < MAX_RETRIES) {
            try {
                Optional<Purchase> existingRetry = purchaseRepository.findByIdempotencyKey(idempotencyKey);
                if (existingRetry.isPresent()) {
                    Purchase p = existingRetry.get();
                    try {
                        PurchaseResponseDTO dto = objectMapper.readValue(p.getResponseSnapshot(), PurchaseResponseDTO.class);
                        if (dto.getId() == null) dto.setId(p.getId());
                        return dto;
                    } catch (Exception e) {
                        return PurchaseResponseDTO.builder()
                                .id(p.getId())
                                .productId(p.getProductId())
                                .quantity(p.getQuantity())
                                .status(p.getStatus())
                                .build();
                    }
                }
                return doPurchase(request, idempotencyKey);
            } catch (jakarta.persistence.OptimisticLockException e) {
                retries++;
                if (retries < MAX_RETRIES) {
                    try {
                        Thread.sleep((long) Math.pow(2, retries) * 100);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException(ie);
                    }
                } else {
                    throw new InsufficientStockException(request.getProductId(), 0, request.getQuantity());
                }
            } catch (InsufficientStockException e) {
                throw e;
            }
        }

        throw new InsufficientStockException(request.getProductId(), 0, request.getQuantity());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PurchaseResponseDTO doPurchase(PurchaseRequestDTO request, String idempotencyKey) {
        Inventory inv = inventoryRepository.findByProductId(request.getProductId())
                .orElseGet(() -> {
                    Inventory newInv = Inventory.builder()
                            .productId(request.getProductId())
                            .available(0)
                            .reserved(0)
                            .version(0L)
                            .updatedAt(java.time.Instant.now())
                            .build();
                    return inventoryRepository.save(newInv);
                });

        int previousAvailable = inv.getAvailable();
        if (inv.getAvailable() < request.getQuantity()) {
            throw new InsufficientStockException(request.getProductId(), inv.getAvailable(), request.getQuantity());
        }

        inv.setAvailable(inv.getAvailable() - request.getQuantity());
        inventoryRepository.save(inv);

        log.atInfo()
                .addKeyValue("event", "INVENTORY_CHANGED")
                .addKeyValue("productId", request.getProductId())
                .addKeyValue("previousAvailable", previousAvailable)
                .addKeyValue("newAvailable", inv.getAvailable())
                .addKeyValue("quantityChanged", request.getQuantity())
                .addKeyValue("reason", "PURCHASE")
                .addKeyValue("correlationId", MDC.get("correlationId"))
                .log("InventoryChanged");

        PurchaseResponseDTO result = PurchaseResponseDTO.builder()
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .status(Purchase.PurchaseStatus.SUCCESS)
                .build();

        try {
            String snapshot = objectMapper.writeValueAsString(result);
            Purchase purchase = Purchase.builder()
                    .idempotencyKey(idempotencyKey)
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .status(Purchase.PurchaseStatus.SUCCESS)
                    .createdAt(java.time.Instant.now())
                    .responseSnapshot(snapshot)
                    .build();
            purchase = purchaseRepository.save(purchase);
            result = PurchaseResponseDTO.builder()
                    .id(purchase.getId())
                    .productId(purchase.getProductId())
                    .quantity(purchase.getQuantity())
                    .status(purchase.getStatus())
                    .build();
        } catch (Exception e) {
            log.warn("Failed to save purchase snapshot", e);
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseResponseDTO getPurchase(UUID purchaseId) {
        return purchaseRepository.findById(purchaseId)
                .map(p -> PurchaseResponseDTO.builder()
                        .id(p.getId())
                        .productId(p.getProductId())
                        .quantity(p.getQuantity())
                        .status(p.getStatus())
                        .build())
                .orElseThrow(() -> new com.store.inventory.exception.PurchaseNotFoundException(purchaseId));
    }
}
