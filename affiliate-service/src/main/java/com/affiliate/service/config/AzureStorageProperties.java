package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage.azure")
public record AzureStorageProperties(String connectionString, String containerName) {
}
