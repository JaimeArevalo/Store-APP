package com.store.products.service;

import com.store.products.domain.Product;
import com.store.products.dto.ProductRequestDTO;
import com.store.products.exception.ProductNotFoundException;
import com.store.products.exception.SkuConflictException;
import com.store.products.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private com.store.products.mapper.ProductMapper productMapper;

    @Mock
    private com.store.products.client.InventoryClient inventoryClient;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void create_shouldCreateProduct() {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU-001")
                .name("Product A")
                .price(new BigDecimal("99.99"))
                .status(ProductRequestDTO.ProductStatus.ACTIVE)
                .build();
        Product saved = Product.builder()
                .id(UUID.randomUUID())
                .sku("SKU-001")
                .name("Product A")
                .price(new BigDecimal("99.99"))
                .build();
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);
        when(productMapper.toEntity(request)).thenReturn(saved);
        when(productRepository.save(any(Product.class))).thenReturn(saved);
        when(productMapper.toResponseDTO(any(Product.class))).thenReturn(com.store.products.dto.ProductResponseDTO.builder()
                .id(saved.getId())
                .sku("SKU-001")
                .name("Product A")
                .price(new BigDecimal("99.99"))
                .build());

        var result = productService.create(request);

        assertNotNull(result);
        assertEquals("SKU-001", result.getSku());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_shouldThrowWhenSkuDuplicate() {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU-001")
                .name("Product A")
                .price(new BigDecimal("99.99"))
                .build();
        when(productRepository.existsBySku("SKU-001")).thenReturn(true);

        assertThrows(SkuConflictException.class, () -> productService.create(request));
        verify(productRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowWhenPriceNegative() {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU-001")
                .name("Product A")
                .price(new BigDecimal("-1"))
                .build();
        when(productRepository.existsBySku("SKU-001")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> productService.create(request));
    }

    @Test
    void findById_shouldThrowWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(id));
    }

    @Test
    void update_shouldUpdateProduct() {
        UUID id = UUID.randomUUID();
        Product existing = Product.builder().id(id).sku("SKU-001").name("Old").price(BigDecimal.ONE).build();
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU-001")
                .name("New Name")
                .price(new BigDecimal("50.00"))
                .build();
        when(productRepository.findById(id)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenReturn(existing);
        when(productMapper.toResponseDTO(any(Product.class))).thenReturn(com.store.products.dto.ProductResponseDTO.builder()
                .id(id).sku("SKU-001").name("New Name").price(new BigDecimal("50.00")).build());

        var result = productService.update(id, request);

        assertNotNull(result);
        assertEquals("New Name", result.getName());
        verify(productMapper).updateEntity(eq(existing), eq(request));
    }

    @Test
    void delete_shouldDeleteWhenNoInventory() {
        UUID id = UUID.randomUUID();
        Product product = Product.builder().id(id).status(Product.ProductStatus.ACTIVE).build();
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(inventoryClient.getAvailableQuantity(id)).thenReturn(0);

        productService.delete(id);

        verify(productRepository).delete(product);
    }

    @Test
    void delete_shouldThrowWhenHasInventory() {
        UUID id = UUID.randomUUID();
        Product product = Product.builder().id(id).status(Product.ProductStatus.ACTIVE).build();
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        when(inventoryClient.getAvailableQuantity(id)).thenReturn(5);

        assertThrows(com.store.products.exception.ProductWithInventoryException.class, () -> productService.delete(id));
        verify(productRepository, never()).delete(any());
    }

    @Test
    void findAll_shouldReturnPaginated() {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
        Product p = Product.builder().id(UUID.randomUUID()).sku("SKU").name("P").price(BigDecimal.ONE).build();
        Page<Product> page = new PageImpl<>(List.of(p), pageable, 1);
        when(productRepository.findAllWithFilters(null, null, pageable)).thenReturn(page);
        when(productMapper.toResponseDTOList(anyList())).thenReturn(List.of(
                com.store.products.dto.ProductResponseDTO.builder().id(p.getId()).sku("SKU").name("P").build()));

        var result = productService.findAll(null, null, pageable);

        assertNotNull(result);
        assertEquals(1, result.getData().size());
        assertEquals(0, result.getMeta().getPage());
        assertEquals(10, result.getMeta().getSize());
    }
}
