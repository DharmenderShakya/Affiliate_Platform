package com.affiliate.service.service.impl;

import com.affiliate.service.config.GcsStorageProperties;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.FileStorageProvider;
import com.affiliate.service.service.StoredFile;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageException;
import com.google.cloud.storage.StorageOptions;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.channels.Channels;
import java.util.concurrent.TimeUnit;

// The Storage client is built lazily - see AmazonS3StorageProvider for why
// (FileStorageProviderFactory forces every FileStorageProvider bean to be
// constructed at startup regardless of which one is actually active).
@Component
public class GoogleCloudStorageProvider implements FileStorageProvider {

    private final GcsStorageProperties properties;
    private volatile Storage storage;

    public GoogleCloudStorageProvider(GcsStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public StorageProvider getProviderType() {
        return StorageProvider.GCS;
    }

    @Override
    public StoredFile store(String storagePath, byte[] content, String mimeType) {
        try {
            BlobId blobId = BlobId.of(requireBucket(), storagePath);
            BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(mimeType).build();
            storage().create(blobInfo, content);
            return new StoredFile(storagePath, getPublicUrl(storagePath));
        } catch (StorageException ex) {
            throw new MediaStorageException("Failed to upload file to Google Cloud Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public InputStream retrieve(String storagePath) {
        try {
            Blob blob = storage().get(BlobId.of(requireBucket(), storagePath));
            if (blob == null) {
                throw new MediaStorageException("No such object in Google Cloud Storage: '" + storagePath + "'");
            }
            return Channels.newInputStream(blob.reader());
        } catch (StorageException ex) {
            throw new MediaStorageException("Failed to read object from Google Cloud Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public void delete(String storagePath) {
        try {
            storage().delete(BlobId.of(requireBucket(), storagePath));
        } catch (StorageException ex) {
            throw new MediaStorageException("Failed to delete object from Google Cloud Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public String getPublicUrl(String storagePath) {
        return "https://storage.googleapis.com/" + requireBucket() + "/" + storagePath;
    }

    // Signing requires a service account with a private key (this app's
    // storage.gcs.credentials-location), not just Application Default
    // Credentials from the metadata server - GCS can't sign with those.
    @Override
    public String generateTemporaryUrl(String storagePath, long expirySeconds) {
        try {
            BlobInfo blobInfo = BlobInfo.newBuilder(BlobId.of(requireBucket(), storagePath)).build();
            URL signedUrl = storage().signUrl(blobInfo, expirySeconds, TimeUnit.SECONDS,
                    Storage.SignUrlOption.withV4Signature());
            return signedUrl.toString();
        } catch (StorageException ex) {
            throw new MediaStorageException("Failed to generate a signed URL for '" + storagePath + "'", ex);
        }
    }

    private String requireBucket() {
        if (properties.bucket() == null || properties.bucket().isBlank()) {
            throw new MediaStorageException("storage.gcs.bucket is not configured");
        }
        return properties.bucket();
    }

    private Storage storage() {
        Storage local = storage;
        if (local == null) {
            synchronized (this) {
                local = storage;
                if (local == null) {
                    local = buildStorage();
                    storage = local;
                }
            }
        }
        return local;
    }

    private Storage buildStorage() {
        try {
            StorageOptions.Builder builder = StorageOptions.newBuilder();
            if (properties.projectId() != null && !properties.projectId().isBlank()) {
                builder.setProjectId(properties.projectId());
            }
            if (properties.credentialsLocation() != null && !properties.credentialsLocation().isBlank()) {
                try (InputStream credentialsStream = new FileInputStream(properties.credentialsLocation())) {
                    builder.setCredentials(GoogleCredentials.fromStream(credentialsStream));
                }
            }
            return builder.build().getService();
        } catch (IOException ex) {
            throw new MediaStorageException("Failed to initialize Google Cloud Storage client", ex);
        }
    }
}
