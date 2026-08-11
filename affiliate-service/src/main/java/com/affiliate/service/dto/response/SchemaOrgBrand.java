package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SchemaOrgBrand(
        @JsonProperty("@type") String type,
        String name
) {
}
