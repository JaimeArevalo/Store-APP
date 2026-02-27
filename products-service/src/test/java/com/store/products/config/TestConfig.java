package com.store.products.config;

import com.store.products.client.InventoryClient;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import java.util.UUID;

@TestConfiguration
public class TestConfig {

    @Bean
    @Primary
    public InventoryClient inventoryClient() {
        InventoryClient mock = Mockito.mock(InventoryClient.class);
        Mockito.when(mock.getAvailableQuantity(Mockito.any(UUID.class))).thenReturn(0);
        return mock;
    }
}
