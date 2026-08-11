package com.affiliate.service.dto.request;

import com.affiliate.service.entity.RobotsDirectiveType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RobotsRuleRequest(
        @Size(max = 100) String userAgent,
        @NotNull RobotsDirectiveType directiveType,
        @NotBlank @Size(max = 500) String path,
        Integer displayOrder
) {
}
