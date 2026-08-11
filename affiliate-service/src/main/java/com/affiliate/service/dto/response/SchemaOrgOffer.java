package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SchemaOrgOffer(
        @JsonProperty("@type") String type,
        String price,
        String priceCurrency,
        String availability
) {
}
