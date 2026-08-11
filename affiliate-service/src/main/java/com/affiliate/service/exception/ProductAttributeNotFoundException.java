package com.affiliate.service.exception;

import java.util.UUID;

public class ProductAttributeNotFoundException extends RuntimeException {

    public ProductAttributeNotFoundException(UUID id) {
        super("No product attribute found with id '" + id + "'");
    }
}
