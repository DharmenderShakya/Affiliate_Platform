package com.affiliate.service.dto.response;

import java.util.UUID;

public record MediaFolderSummary(
        UUID id,
        String folderName,
        String folderPath
) {
}
