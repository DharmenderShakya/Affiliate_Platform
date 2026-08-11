package com.affiliate.service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SettingGroupRequest(
        @NotBlank @Size(max = 100) String groupName,
        @Size(max = 500) String description,
        Integer displayOrder,
        Boolean active
) {
}
