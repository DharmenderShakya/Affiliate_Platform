package com.affiliate.service.service;

import com.affiliate.service.entity.StorageProvider;

import java.io.InputStream;

/**
 * Strategy interface: one implementation per storage backend (local disk,
 * S3, Azure Blob, GCS, ...). MediaServiceImpl depends only on this contract
 * (resolved per-call via FileStorageProviderFactory using the active
 * StorageProvider), so switching - or adding - a backend never requires
 * touching the upload/download/delete orchestration in MediaServiceImpl.
 *
 * <p>Named FileStorageProvider (not StorageProvider) to avoid colliding with
 * the {@link StorageProvider} enum, which selects which implementation of
 * this interface to use.
 */
public interface FileStorageProvider {

    StorageProvider getProviderType();

    StoredFile store(String storagePath, byte[] content, String mimeType);

    InputStream retrieve(String storagePath);

    void delete(String storagePath);

    String getPublicUrl(String storagePath);

    /**
     * A time-limited URL for private/direct access, valid for expirySeconds.
     * Local disk has no native presigning, so LocalStorageProvider signs and
     * this application itself must verify (no verification endpoint exists
     * yet - it's a separate, later concern).
     */
    String generateTemporaryUrl(String storagePath, long expirySeconds);
}
