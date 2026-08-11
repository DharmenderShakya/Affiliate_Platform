package com.affiliate.service.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

// Generic schema.org markup (WebPage/CollectionPage/Organization, selected via
// the "type" field) for entities that don't have a richer, dedicated shape.
public record SchemaOrgWebPageResponse(
        @JsonProperty("@context") String context,
        @JsonProperty("@type") String type,
        String name,
        String description,
        String url
) {
}
