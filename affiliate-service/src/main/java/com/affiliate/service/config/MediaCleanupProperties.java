package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "media.cleanup")
public record MediaCleanupProperties(Integer retentionDays) {
}
