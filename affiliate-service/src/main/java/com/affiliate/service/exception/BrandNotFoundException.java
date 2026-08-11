package com.affiliate.service.exception;

import java.util.UUID;

public class BrandNotFoundException extends RuntimeException {

    public BrandNotFoundException(UUID brandId) {
        super("No brand found with id '" + brandId + "'");
    }

    public BrandNotFoundException(String slug) {
        super("No brand found with slug '" + slug + "'");
    }
}
