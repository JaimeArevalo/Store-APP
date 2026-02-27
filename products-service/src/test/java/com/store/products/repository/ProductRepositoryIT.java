package com.store.products.repository;

import com.store.products.domain.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class ProductRepositoryIT {

    @Autowired
    private ProductRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void findBySku_shouldReturnProduct() {
        Product p = Product.builder()
                .sku("SKU-TEST")
                .name("Test Product")
                .price(BigDecimal.TEN)
                .status(Product.ProductStatus.ACTIVE)
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();
        entityManager.persist(p);
        entityManager.flush();

        Optional<Product> found = repository.findBySku("SKU-TEST");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Product");
    }

    @Test
    void existsBySku_shouldReturnTrueWhenExists() {
        Product p = Product.builder()
                .sku("SKU-EXISTS")
                .name("P")
                .price(BigDecimal.ONE)
                .status(Product.ProductStatus.ACTIVE)
                .createdAt(java.time.Instant.now())
                .updatedAt(java.time.Instant.now())
                .build();
        entityManager.persist(p);
        entityManager.flush();

        assertThat(repository.existsBySku("SKU-EXISTS")).isTrue();
        assertThat(repository.existsBySku("SKU-NOT")).isFalse();
    }

    @Test
    void findAllWithFilters_shouldFilterByStatus() {
        Product p1 = Product.builder().sku("S1").name("P1").price(BigDecimal.ONE).status(Product.ProductStatus.ACTIVE)
                .createdAt(java.time.Instant.now()).updatedAt(java.time.Instant.now()).build();
        Product p2 = Product.builder().sku("S2").name("P2").price(BigDecimal.ONE).status(Product.ProductStatus.INACTIVE)
                .createdAt(java.time.Instant.now()).updatedAt(java.time.Instant.now()).build();
        entityManager.persist(p1);
        entityManager.persist(p2);
        entityManager.flush();

        Page<Product> active = repository.findAllWithFilters(Product.ProductStatus.ACTIVE, null, PageRequest.of(0, 10));
        assertThat(active.getContent()).hasSize(1);
        assertThat(active.getContent().get(0).getStatus()).isEqualTo(Product.ProductStatus.ACTIVE);
    }
}
