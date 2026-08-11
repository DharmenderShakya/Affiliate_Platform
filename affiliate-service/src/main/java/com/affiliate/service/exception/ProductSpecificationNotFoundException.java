package com.affiliate.service.exception;

import java.util.UUID;

public class ProductSpecificationNotFoundException extends RuntimeException {

    public ProductSpecificationNotFoundException(UUID id) {
        super("No product specification found with id '" + id + "'");
    }
}
