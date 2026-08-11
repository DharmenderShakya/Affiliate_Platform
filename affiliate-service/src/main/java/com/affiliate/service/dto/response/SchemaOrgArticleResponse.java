package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

// Serializes directly to valid schema.org Article JSON-LD. Deterministically
// derived from existing guide fields - not AI-generated, since structured
// markup needs to be reliably valid, not just plausible-looking.
public record SchemaOrgArticleResponse(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String headline,
        String description,
        String image,
        SchemaOrgAuthor author,
        String datePublished,
        String dateModified
) {
}
