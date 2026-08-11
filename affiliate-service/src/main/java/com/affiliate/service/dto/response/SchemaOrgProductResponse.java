package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

// Serializes directly to valid schema.org Product JSON-LD. Deterministically
// derived from existing product fields - not AI-generated, since structured
// markup needs to be reliably valid, not just plausible-looking.
public record SchemaOrgProductResponse(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String name,
        String description,
        String image,
        String sku,
        SchemaOrgBrand brand,
        SchemaOrgOffer offers
) {
}
