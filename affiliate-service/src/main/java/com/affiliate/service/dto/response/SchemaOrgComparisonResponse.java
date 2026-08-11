package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Serializes directly to valid schema.org ItemList JSON-LD, listing the
// compared products as Product/Offer entries. Deterministically derived from
// existing comparison and product fields - not AI-generated, since
// structured markup needs to be reliably valid, not just plausible-looking.
public record SchemaOrgComparisonResponse(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String name,
        String description,
        int numberOfItems,
        List<SchemaOrgComparisonListItem> itemListElement
) {
}
