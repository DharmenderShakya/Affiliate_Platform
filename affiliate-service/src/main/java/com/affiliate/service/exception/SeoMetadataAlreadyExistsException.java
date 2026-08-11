package com.affiliate.service.exception;

import com.affiliate.service.entity.SeoEntityType;

import java.util.UUID;

public class SeoMetadataAlreadyExistsException extends RuntimeException {

    public SeoMetadataAlreadyExistsException(SeoEntityType entityType, UUID entityId) {
        super("SEO metadata already exists for " + entityType + " '" + entityId + "'");
    }

    public SeoMetadataAlreadyExistsException(String urlPath) {
        super("SEO metadata already exists for url path '" + urlPath + "'");
    }
}
