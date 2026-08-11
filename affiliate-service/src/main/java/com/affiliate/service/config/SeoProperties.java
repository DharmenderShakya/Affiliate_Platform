package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "seo")
public record SeoProperties(String baseUrl) {
}
