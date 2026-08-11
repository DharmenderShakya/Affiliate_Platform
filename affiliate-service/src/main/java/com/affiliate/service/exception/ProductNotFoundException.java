package com.affiliate.service.exception;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(UUID productId) {
        super("No product found with id '" + productId + "'");
    }

    public ProductNotFoundException(String slug) {
        super("No product found with slug '" + slug + "'");
    }
}
