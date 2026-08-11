package com.affiliate.service.dto.response;

import com.affiliate.service.entity.MediaModuleType;
import com.affiliate.service.entity.StorageProvider;

import java.time.Instant;
import java.util.UUID;

// storagePath is deliberately omitted - it's an internal storage-provider
// detail (e.g. an S3 key or local disk path), not something API consumers
// need; they use publicUrl/thumbnailUrl instead.
public record MediaResponse(
        UUID id,
        String fileName,
        String originalFileName,
        String fileExtension,
        String mimeType,
        long fileSize,
        String checksum,
        StorageProvider storageProvider,
        String publicUrl,
        String thumbnailUrl,
        MediaModuleType moduleType,
        UUID referenceId,
        MediaFolderSummary folder,
        Integer width,
        Integer height,
        boolean active,
        boolean deleted,
        UUID uploadedById,
        String uploadedByName,
        Instant uploadedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
