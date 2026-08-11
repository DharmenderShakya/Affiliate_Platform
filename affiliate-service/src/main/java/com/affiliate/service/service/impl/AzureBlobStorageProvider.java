package com.affiliate.service.service.impl;

import com.affiliate.service.config.AzureStorageProperties;
import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.exception.MediaStorageException;
import com.affiliate.service.service.FileStorageProvider;
import com.affiliate.service.service.StoredFile;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.azure.storage.blob.models.BlobStorageException;
import com.azure.storage.blob.sas.BlobSasPermission;
import com.azure.storage.blob.sas.BlobServiceSasSignatureValues;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.OffsetDateTime;

// The container client is built lazily - see AmazonS3StorageProvider for why
// (FileStorageProviderFactory forces every FileStorageProvider bean to be
// constructed at startup regardless of which one is actually active).
@Component
public class AzureBlobStorageProvider implements FileStorageProvider {

    private final AzureStorageProperties properties;
    private volatile BlobContainerClient containerClient;

    public AzureBlobStorageProvider(AzureStorageProperties properties) {
        this.properties = properties;
    }

    @Override
    public StorageProvider getProviderType() {
        return StorageProvider.AZURE_BLOB;
    }

    @Override
    public StoredFile store(String storagePath, byte[] content, String mimeType) {
        try {
            BlobClient blobClient = containerClient().getBlobClient(storagePath);
            blobClient.upload(new ByteArrayInputStream(content), content.length, true);
            blobClient.setHttpHeaders(new BlobHttpHeaders().setContentType(mimeType));
            return new StoredFile(storagePath, getPublicUrl(storagePath));
        } catch (BlobStorageException ex) {
            throw new MediaStorageException("Failed to upload file to Azure Blob Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public InputStream retrieve(String storagePath) {
        try {
            return containerClient().getBlobClient(storagePath).openInputStream();
        } catch (BlobStorageException ex) {
            throw new MediaStorageException("Failed to read blob from Azure Blob Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public void delete(String storagePath) {
        try {
            containerClient().getBlobClient(storagePath).deleteIfExists();
        } catch (BlobStorageException ex) {
            throw new MediaStorageException("Failed to delete blob from Azure Blob Storage at '" + storagePath + "'", ex);
        }
    }

    @Override
    public String getPublicUrl(String storagePath) {
        return containerClient().getBlobClient(storagePath).getBlobUrl();
    }

    @Override
    public String generateTemporaryUrl(String storagePath, long expirySeconds) {
        try {
            BlobClient blobClient = containerClient().getBlobClient(storagePath);
            BlobSasPermission permission = new BlobSasPermission().setReadPermission(true);
            OffsetDateTime expiry = OffsetDateTime.now().plusSeconds(expirySeconds);
            BlobServiceSasSignatureValues sasValues = new BlobServiceSasSignatureValues(expiry, permission);
            String sasToken = blobClient.generateSas(sasValues);
            return blobClient.getBlobUrl() + "?" + sasToken;
        } catch (BlobStorageException ex) {
            throw new MediaStorageException("Failed to generate a SAS URL for '" + storagePath + "'", ex);
        }
    }

    private BlobContainerClient containerClient() {
        BlobContainerClient local = containerClient;
        if (local == null) {
            synchronized (this) {
                local = containerClient;
                if (local == null) {
                    local = buildContainerClient();
                    containerClient = local;
                }
            }
        }
        return local;
    }

    private BlobContainerClient buildContainerClient() {
        if (properties.connectionString() == null || properties.connectionString().isBlank()) {
            throw new MediaStorageException("storage.azure.connection-string is not configured");
        }
        if (properties.containerName() == null || properties.containerName().isBlank()) {
            throw new MediaStorageException("storage.azure.container-name is not configured");
        }
        BlobServiceClient serviceClient = new BlobServiceClientBuilder()
                .connectionString(properties.connectionString())
                .buildClient();
        return serviceClient.getBlobContainerClient(properties.containerName());
    }
}
