package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SchemaOrgComparisonListItem(
        @JsonProperty("@type") String type,
        int position,
        SchemaOrgComparisonProduct item
) {
}
