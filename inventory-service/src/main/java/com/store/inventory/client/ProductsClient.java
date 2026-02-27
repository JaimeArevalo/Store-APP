package com.store.inventory.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.inventory.exception.ProductNotFoundException;
import com.store.inventory.exception.ServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@Component
public class ProductsClient {

    private final WebClient webClient;
    private final String internalApiKey;

    public ProductsClient(
            WebClient.Builder builder,
            @Value("${app.products-service-url}") String baseUrl,
            @Value("${app.internal-api-key}") String internalApiKey,
            ObjectMapper objectMapper) {
        this.internalApiKey = internalApiKey;
        this.webClient = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @CircuitBreaker(name = "products-service", fallbackMethod = "getProductByIdFallback")
    @Retry(name = "products-service")
    public ProductInfo getProductById(UUID productId) {
        String correlationId = MDC.get("correlationId");
        return webClient.get()
                .uri("/internal/products/id/{id}", productId)
                .header("X-API-Key", internalApiKey)
                .header("X-Correlation-ID", correlationId != null ? correlationId : java.util.UUID.randomUUID().toString())
                .retrieve()
                .bodyToMono(JsonNode.class)
                .timeout(Duration.ofSeconds(5))
                .map(node -> {
                    JsonNode data = node.path("data");
                    if (data.isMissingNode()) {
                        throw new ProductNotFoundException(productId);
                    }
                    JsonNode attrs = data.path("attributes");
                    return new ProductInfo(
                            UUID.fromString(data.path("id").asText()),
                            attrs.path("sku").asText(),
                            attrs.path("name").asText()
                    );
                })
                .onErrorResume(WebClientResponseException.NotFound.class, e -> Mono.error(new ProductNotFoundException(productId)))
                .onErrorResume(WebClientResponseException.class, e -> Mono.error(new ServiceUnavailableException("Products service error: " + e.getMessage())))
                .block();
    }

    public ProductInfo getProductByIdFallback(UUID productId, Exception ex) {
        throw new ServiceUnavailableException("Products service is currently unavailable. Please try again later.");
    }

    public record ProductInfo(UUID id, String sku, String name) {}
}
