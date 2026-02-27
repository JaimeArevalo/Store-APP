package com.store.products.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.UUID;

@Component
public class InventoryClient {

    private final RestTemplate restTemplate;
    private final String inventoryServiceUrl;
    private final String internalApiKey;

    public InventoryClient(RestTemplate restTemplate,
                          @Value("${app.inventory-service-url:http://localhost:8082}") String inventoryServiceUrl,
                          @Value("${app.internal-api-key}") String internalApiKey) {
        this.restTemplate = restTemplate;
        this.inventoryServiceUrl = inventoryServiceUrl;
        this.internalApiKey = internalApiKey;
    }

    public int getAvailableQuantity(UUID productId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-API-Key", internalApiKey);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            String url = inventoryServiceUrl + "/internal/inventory/" + productId + "/available";
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
            if (response.getBody() != null && response.getBody().containsKey("available")) {
                Object avail = response.getBody().get("available");
                if (avail instanceof Number) {
                    return ((Number) avail).intValue();
                }
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }
}
