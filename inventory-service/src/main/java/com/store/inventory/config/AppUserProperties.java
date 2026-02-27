package com.store.inventory.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "app")
@Data
public class AppUserProperties {

    private List<AppUser> users = List.of();

    @Data
    public static class AppUser {
        private String username;
        private String password;
        private List<String> roles;
    }
}
