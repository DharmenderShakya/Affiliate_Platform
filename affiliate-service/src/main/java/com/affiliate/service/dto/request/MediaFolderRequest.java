package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MediaFolderRequest(
        @NotBlank @Size(max = 150) String folderName,
        Long parentFolderId,
        Boolean active
) {
}
