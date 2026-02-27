package com.store.products.exception;

public class SkuConflictException extends RuntimeException {

    public SkuConflictException(String sku) {
        super("A product with SKU '" + sku + "' already exists");
    }
}
