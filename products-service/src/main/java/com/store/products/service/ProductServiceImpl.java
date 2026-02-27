package com.store.products.service;

import com.store.products.client.InventoryClient;
import com.store.products.domain.Product;
import com.store.products.dto.PageResponseDTO;
import com.store.products.dto.ProductRequestDTO;
import com.store.products.dto.ProductResponseDTO;
import com.store.products.exception.ProductNotFoundException;
import com.store.products.exception.ProductWithInventoryException;
import com.store.products.exception.SkuConflictException;
import com.store.products.mapper.ProductMapper;
import com.store.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final InventoryClient inventoryClient;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<ProductResponseDTO> findAll(Product.ProductStatus status, String search, Pageable pageable) {
        Page<Product> page = productRepository.findAllWithFilters(status, search, pageable);
        List<ProductResponseDTO> content = productMapper.toResponseDTOList(page.getContent());
        return buildPageResponse(content, page);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO findById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return productMapper.toResponseDTO(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDTO findBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ProductNotFoundException(sku));
        return productMapper.toResponseDTO(product);
    }

    @Override
    public ProductResponseDTO create(ProductRequestDTO request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new SkuConflictException(request.getSku());
        }
        if (request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be greater than or equal to 0");
        }
        Product product = productMapper.toEntity(request);
        product = productRepository.save(product);
        log.info("Product created: id={}, sku={}", product.getId(), product.getSku());
        return productMapper.toResponseDTO(product);
    }

    @Override
    public ProductResponseDTO update(UUID id, ProductRequestDTO request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        if (request.getSku() != null && !request.getSku().equals(product.getSku()) 
                && productRepository.existsBySku(request.getSku())) {
            throw new SkuConflictException(request.getSku());
        }
        if (request.getPrice() != null && request.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be greater than or equal to 0");
        }
        productMapper.updateEntity(product, request);
        product = productRepository.save(product);
        log.info("Product updated: id={}, sku={}", product.getId(), product.getSku());
        return productMapper.toResponseDTO(product);
    }

    @Override
    public void delete(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        if (product.getStatus() == Product.ProductStatus.ACTIVE) {
            int available = inventoryClient.getAvailableQuantity(id);
            if (available > 0) {
                throw new ProductWithInventoryException(id, available);
            }
        }
        productRepository.delete(product);
        log.info("Product deleted: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveInventory(UUID productId) {
        return inventoryClient.getAvailableQuantity(productId) > 0;
    }

    private PageResponseDTO<ProductResponseDTO> buildPageResponse(List<ProductResponseDTO> content, Page<Product> page) {
        int pageNum = page.getNumber();
        int size = page.getSize();
        long totalElements = page.getTotalElements();
        int totalPages = page.getTotalPages();

        String basePath = "/api/v1/products";
        String self = basePath + "?page=" + pageNum + "&size=" + size;
        String next = page.hasNext() ? basePath + "?page=" + (pageNum + 1) + "&size=" + size : null;
        String prev = page.hasPrevious() ? basePath + "?page=" + (pageNum - 1) + "&size=" + size : null;

        return PageResponseDTO.<ProductResponseDTO>builder()
                .data(content)
                .meta(PageResponseDTO.PageMeta.builder()
                        .page(pageNum)
                        .size(size)
                        .totalElements(totalElements)
                        .totalPages(totalPages)
                        .build())
                .links(PageResponseDTO.PageLinks.builder()
                        .self(self)
                        .next(next)
                        .prev(prev)
                        .build())
                .build();
    }

    public static Pageable createPageable(int page, int size, String sortParam) {
        Sort sort = parseSort(sortParam);
        return PageRequest.of(page, Math.min(size, 100), sort);
    }

    private static Sort parseSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sortParam.toLowerCase()) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "created_at_asc" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "created_at_desc" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }
}
