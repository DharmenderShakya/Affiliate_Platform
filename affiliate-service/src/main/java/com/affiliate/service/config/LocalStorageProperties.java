package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// signedUrlSecret HMAC-signs LocalStorageProvider's temporary URLs (expiry +
// signature query params) - unlike S3/Azure/GCS, local disk has no built-in
// presigning, so this app signs and must itself verify these URLs.
@ConfigurationProperties(prefix = "storage.local")
public record LocalStorageProperties(String basePath, String publicUrlPrefix, String signedUrlSecret) {
}
