package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SchemaOrgComparisonProduct(
        @JsonProperty("@type") String type,
        String name,
        String image,
        String url,
        SchemaOrgOffer offers
) {
}
