package com.store.products.service;

import com.store.products.domain.Product;
import com.store.products.dto.PageResponseDTO;
import com.store.products.dto.ProductRequestDTO;
import com.store.products.dto.ProductResponseDTO;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    PageResponseDTO<ProductResponseDTO> findAll(Product.ProductStatus status, String search, Pageable pageable);

    ProductResponseDTO findById(UUID id);

    ProductResponseDTO findBySku(String sku);

    ProductResponseDTO create(ProductRequestDTO request);

    ProductResponseDTO update(UUID id, ProductRequestDTO request);

    void delete(UUID id);

    boolean hasActiveInventory(UUID productId);
}
