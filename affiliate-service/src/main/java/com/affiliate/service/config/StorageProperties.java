package com.affiliate.service.config;

import com.affiliate.service.entity.StorageProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;

// Selects which registered FileStorageProvider strategy MediaServiceImpl
// uploads new files through (see FileStorageProviderFactory). Existing Media
// rows keep whatever provider they were actually uploaded to, recorded on
// storageProvider - switching activeProvider never moves already-stored files.
@ConfigurationProperties(prefix = "storage")
public record StorageProperties(StorageProvider activeProvider) {
}
