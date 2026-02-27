package com.store.products.exception;

import java.util.UUID;

public class ProductWithInventoryException extends RuntimeException {

    private final UUID productId;
    private final int availableQuantity;

    public ProductWithInventoryException(UUID productId, int availableQuantity) {
        super("Cannot delete ACTIVE product with id " + productId + " because it has " + availableQuantity + " units in inventory");
        this.productId = productId;
        this.availableQuantity = availableQuantity;
    }

    public UUID getProductId() {
        return productId;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
