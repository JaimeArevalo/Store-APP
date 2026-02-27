package com.store.products.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@org.springframework.context.annotation.Import(com.store.products.config.TestConfig.class)
class ProductApiIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

    private String getToken() {
        ResponseEntity<Map> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/v1/auth/login",
                Map.of("username", "admin", "password", "admin123"),
                Map.class
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return (String) response.getBody().get("token");
    }

    @Test
    void fullFlow_createGetUpdateDelete() throws Exception {
        String token = getToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Create
        Map<String, Object> createBody = Map.of(
                "sku", "SKU-IT-" + System.currentTimeMillis(),
                "name", "Integration Test Product",
                "price", 99.99,
                "status", "ACTIVE"
        );
        ResponseEntity<String> createResp = restTemplate.exchange(
                getBaseUrl() + "/api/v1/products",
                HttpMethod.POST,
                new HttpEntity<>(createBody, headers),
                String.class
        );
        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        JsonNode createData = objectMapper.readTree(createResp.getBody());
        String id = createData.path("data").path("id").asText();

        // Get
        ResponseEntity<String> getResp = restTemplate.exchange(
                getBaseUrl() + "/api/v1/products/" + id,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
        assertThat(getResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResp.getBody()).contains("Integration Test Product");

        // Update
        Map<String, Object> updateBody = Map.of(
                "sku", createBody.get("sku"),
                "name", "Updated Name",
                "price", 49.99,
                "status", "ACTIVE"
        );
        ResponseEntity<String> updateResp = restTemplate.exchange(
                getBaseUrl() + "/api/v1/products/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updateBody, headers),
                String.class
        );
        assertThat(updateResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateResp.getBody()).contains("Updated Name");

        // Delete
        ResponseEntity<Void> deleteResp = restTemplate.exchange(
                getBaseUrl() + "/api/v1/products/" + id,
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class
        );
        assertThat(deleteResp.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify deleted
        ResponseEntity<String> getAfterDelete = restTemplate.exchange(
                getBaseUrl() + "/api/v1/products/" + id,
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
        assertThat(getAfterDelete.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
