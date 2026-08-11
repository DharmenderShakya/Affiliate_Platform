package com.affiliate.service.dto.request;

import com.affiliate.service.entity.MediaModuleType;
import com.affiliate.service.entity.MediaType;
import com.affiliate.service.entity.StorageProvider;

import java.util.UUID;

public record MediaSearchRequest(
        String keyword,
        MediaModuleType moduleType,
        UUID referenceId,
        Long folderId,
        MediaType mediaType,
        Boolean active,
        Boolean deleted,
        StorageProvider storageProvider
) {
}
