package com.affiliate.service.exception;

import com.affiliate.service.entity.SeoEntityType;

import java.util.UUID;

public class SeoEntityReferenceNotFoundException extends RuntimeException {

    public SeoEntityReferenceNotFoundException(SeoEntityType entityType, UUID entityId) {
        super("No " + entityType + " found with id '" + entityId + "' to attach SEO metadata to");
    }
}
