package com.affiliate.service.dto.request;

import com.affiliate.service.entity.MediaModuleType;

import java.util.UUID;

// Metadata accompanying an upload (single or multiple - the same metadata
// applies to every file in a batch). The file content itself travels as
// multipart data, not through this DTO.
public record MediaUploadRequest(
        MediaModuleType moduleType,
        UUID referenceId,
        Long folderId
) {
}
