package com.affiliate.service.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

// credentialsLocation is optional - when blank, GoogleCloudStorageProvider
// falls back to Application Default Credentials (GOOGLE_APPLICATION_CREDENTIALS
// env var, gcloud CLI login, or the GCE/GKE metadata server).
@ConfigurationProperties(prefix = "storage.gcs")
public record GcsStorageProperties(String bucket, String projectId, String credentialsLocation) {
}
