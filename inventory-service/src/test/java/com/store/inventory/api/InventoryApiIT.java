package com.store.inventory.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Inventory Service Integration Tests")
class InventoryApiIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("inventory_test")
            .withUsername("test")
            .withPassword("test");

    static WireMockServer wireMock;

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcTemplate jdbcTemplate;

    private static final UUID PRODUCT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final String VALID_PRODUCT_RESPONSE = """
            {
              "data": {
                "id": "00000000-0000-0000-0000-000000000001",
                "type": "products",
                "attributes": {
                  "sku": "SKU-IT-001",
                  "name": "Integration Test Product",
                  "price": 99.99,
                  "status": "ACTIVE"
                }
              }
            }
            """;

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
        registry.add("spring.jpa.properties.hibernate.default_schema", () -> "inventory");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        // WireMock URL for products service
        wireMock = new WireMockServer(wireMockConfig().dynamicPort());
        wireMock.start();
        WireMock.configureFor("localhost", wireMock.port());
        registry.add("app.products-service-url", () -> "http://localhost:" + wireMock.port());
    }

    @BeforeEach
    void setUp() {
        wireMock.resetAll();
        cleanTables();
    }

    @AfterAll
    static void tearDown() {
        wireMock.stop();
    }

    // ── GET /api/v1/inventory/{productId} ──────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("GET inventory returns zero when no record exists")
    void getInventory_returnsZeroWhenNoRecord() throws Exception {
        mockMvc.perform(get("/api/v1/inventory/{id}", PRODUCT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.available").value(0))
                .andExpect(jsonPath("$.data.attributes.reserved").value(0));
    }

    @Test
    @Order(2)
    @DisplayName("PUT inventory creates and updates stock correctly")
    void updateStock_createsAndUpdates() throws Exception {
        mockMvc.perform(put("/api/v1/inventory/{id}", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("available", 50))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.available").value(50));

        mockMvc.perform(get("/api/v1/inventory/{id}", PRODUCT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.available").value(50));
    }

    // ── POST /api/v1/purchases ─────────────────────────────────────────────────

    @Test
    @Order(3)
    @DisplayName("POST purchase - happy path: decrements stock")
    void createPurchase_happyPath() throws Exception {
        // Setup inventory
        seedInventory(PRODUCT_ID, 20);

        // Setup WireMock for products service
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/internal/products/id/" + PRODUCT_ID))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(VALID_PRODUCT_RESPONSE)
                        .withStatus(200)));

        String body = buildPurchaseBody(PRODUCT_ID, 5);
        String idempotencyKey = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", idempotencyKey)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.attributes.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.attributes.quantity").value(5));

        // Verify stock was decremented
        mockMvc.perform(get("/api/v1/inventory/{id}", PRODUCT_ID))
                .andExpect(jsonPath("$.data.attributes.available").value(15));
    }

    @Test
    @Order(4)
    @DisplayName("POST purchase - idempotency: duplicate key returns same result")
    void createPurchase_idempotent() throws Exception {
        seedInventory(PRODUCT_ID, 30);
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/internal/products/id/" + PRODUCT_ID))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(VALID_PRODUCT_RESPONSE)
                        .withStatus(200)));

        String body = buildPurchaseBody(PRODUCT_ID, 3);
        String key = UUID.randomUUID().toString();

        // First call
        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", key)
                        .content(body))
                .andExpect(status().isCreated());

        // Second call with same key - should NOT deduct stock again
        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", key)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.attributes.status").value("SUCCESS"));

        // Stock should only be deducted once (27 remaining, not 24)
        mockMvc.perform(get("/api/v1/inventory/{id}", PRODUCT_ID))
                .andExpect(jsonPath("$.data.attributes.available").value(27));
    }

    @Test
    @Order(5)
    @DisplayName("POST purchase - returns 409 when insufficient stock")
    void createPurchase_insufficientStock() throws Exception {
        seedInventory(PRODUCT_ID, 2);
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/internal/products/id/" + PRODUCT_ID))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(VALID_PRODUCT_RESPONSE)
                        .withStatus(200)));

        String body = buildPurchaseBody(PRODUCT_ID, 10);

        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[0].code").value("INSUFFICIENT_STOCK"));
    }

    @Test
    @Order(6)
    @DisplayName("POST purchase - returns 404 when product does not exist")
    void createPurchase_productNotFound() throws Exception {
        wireMock.stubFor(WireMock.get(urlPathMatching("/internal/products/id/.*"))
                .willReturn(aResponse().withStatus(404)));

        String body = buildPurchaseBody(PRODUCT_ID, 1);

        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(7)
    @DisplayName("POST purchase - returns 503 when products service is unavailable")
    void createPurchase_serviceUnavailable() throws Exception {
        wireMock.stubFor(WireMock.get(urlPathMatching("/internal/products/id/.*"))
                .willReturn(aResponse().withStatus(500)));

        String body = buildPurchaseBody(PRODUCT_ID, 1);

        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .content(body))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.errors[0].code").value("DEPENDENCY_UNAVAILABLE"));
    }

    @Test
    @Order(8)
    @DisplayName("POST purchase - returns 400 when Idempotency-Key header is missing")
    void createPurchase_missingIdempotencyKey() throws Exception {
        String body = buildPurchaseBody(PRODUCT_ID, 1);

        mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // ── GET /api/v1/purchases/{id} ─────────────────────────────────────────────

    @Test
    @Order(9)
    @DisplayName("GET purchase - returns purchase details after creation")
    void getPurchase_returnsDetails() throws Exception {
        seedInventory(PRODUCT_ID, 50);
        wireMock.stubFor(WireMock.get(urlPathEqualTo("/internal/products/id/" + PRODUCT_ID))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(VALID_PRODUCT_RESPONSE)
                        .withStatus(200)));

        String key = UUID.randomUUID().toString();
        String body = buildPurchaseBody(PRODUCT_ID, 2);

        String response = mockMvc.perform(post("/api/v1/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Idempotency-Key", key)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String purchaseId = objectMapper.readTree(response).path("data").path("id").asText();

        mockMvc.perform(get("/api/v1/purchases/{id}", purchaseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.quantity").value(2))
                .andExpect(jsonPath("$.data.attributes.status").value("SUCCESS"));
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    private void cleanTables() {
        jdbcTemplate.execute("DELETE FROM inventory.purchases");
        jdbcTemplate.execute("DELETE FROM inventory.inventory");
    }

    private void seedInventory(UUID productId, int available) {
        jdbcTemplate.update(
                "INSERT INTO inventory.inventory (id, product_id, available, reserved, version, updated_at) " +
                "VALUES (gen_random_uuid(), ?, ?, 0, 0, NOW()) ON CONFLICT (product_id) DO UPDATE SET available = ?",
                productId, available, available
        );
    }

    private String buildPurchaseBody(UUID productId, int quantity) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "data", Map.of(
                        "type", "purchases",
                        "attributes", Map.of(
                                "productId", productId.toString(),
                                "quantity", quantity
                        )
                )
        ));
    }
}
