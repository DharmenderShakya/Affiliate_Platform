package com.affiliate.service.exception;

import com.affiliate.service.entity.SeoEntityType;

import java.util.UUID;

public class SeoMetadataNotFoundException extends RuntimeException {

    public SeoMetadataNotFoundException(UUID id) {
        super("No SEO metadata found with id '" + id + "'");
    }

    public SeoMetadataNotFoundException(SeoEntityType entityType, UUID entityId) {
        super("No SEO metadata found for " + entityType + " '" + entityId + "'");
    }

    public SeoMetadataNotFoundException(String urlPath) {
        super("No SEO metadata found for url path '" + urlPath + "'");
    }
}
