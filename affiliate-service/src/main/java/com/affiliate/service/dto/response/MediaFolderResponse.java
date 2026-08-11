package com.affiliate.service.dto.response;

import java.time.Instant;
import java.util.UUID;

public record MediaFolderResponse(
        UUID id,
        String folderName,
        String folderPath,
        UUID parentFolderId,
        String parentFolderName,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
