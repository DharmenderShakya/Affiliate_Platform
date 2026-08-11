package com.affiliate.service.exception;

import java.util.UUID;

public class ProductImageNotFoundException extends RuntimeException {

    public ProductImageNotFoundException(UUID id) {
        super("No product image found with id '" + id + "'");
    }
}
