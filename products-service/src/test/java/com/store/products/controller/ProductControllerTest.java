package com.store.products.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.products.domain.Product;
import com.store.products.dto.ProductRequestDTO;
import com.store.products.dto.ProductResponseDTO;
import com.store.products.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    @WithMockUser
    void list_shouldReturn200() throws Exception {
        var page = com.store.products.dto.PageResponseDTO.<ProductResponseDTO>builder()
                .data(List.of(ProductResponseDTO.builder().id(UUID.randomUUID()).sku("SKU-1").name("P1").price(BigDecimal.ONE).build()))
                .meta(new com.store.products.dto.PageResponseDTO.PageMeta(0, 10, 1, 1))
                .links(new com.store.products.dto.PageResponseDTO.PageLinks("/api/v1/products?page=0&size=10", null, null))
                .build();
        when(productService.findAll(any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.meta").exists());
    }

    @Test
    @WithMockUser
    void getById_shouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();
        ProductResponseDTO dto = ProductResponseDTO.builder()
                .id(id)
                .sku("SKU-1")
                .name("Product 1")
                .price(new BigDecimal("99.99"))
                .status(ProductRequestDTO.ProductStatus.ACTIVE)
                .build();
        when(productService.findById(id)).thenReturn(dto);

        mockMvc.perform(get("/api/v1/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.sku").value("SKU-1"))
                .andExpect(jsonPath("$.data.attributes.name").value("Product 1"));
    }

    @Test
    @WithMockUser
    void create_shouldReturn201() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU-NEW")
                .name("New Product")
                .price(new BigDecimal("49.99"))
                .status(ProductRequestDTO.ProductStatus.ACTIVE)
                .build();
        UUID id = UUID.randomUUID();
        ProductResponseDTO dto = ProductResponseDTO.builder()
                .id(id)
                .sku("SKU-NEW")
                .name("New Product")
                .price(new BigDecimal("49.99"))
                .status(ProductRequestDTO.ProductStatus.ACTIVE)
                .build();
        when(productService.create(any(ProductRequestDTO.class))).thenReturn(dto);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.attributes.sku").value("SKU-NEW"));
    }

    @Test
    @WithMockUser
    void create_withInvalidPrice_shouldReturn422() throws Exception {
        ProductRequestDTO request = ProductRequestDTO.builder()
                .sku("SKU")
                .name("P")
                .price(new BigDecimal("-1"))
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }
}
