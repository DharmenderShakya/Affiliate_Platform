package com.affiliate.service.exception;

import java.util.UUID;

public class ProductFaqNotFoundException extends RuntimeException {

    public ProductFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
