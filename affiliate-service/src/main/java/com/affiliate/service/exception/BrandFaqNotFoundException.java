package com.affiliate.service.exception;

import java.util.UUID;

public class BrandFaqNotFoundException extends RuntimeException {

    public BrandFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
