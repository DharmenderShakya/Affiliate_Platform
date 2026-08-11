package com.affiliate.service.exception;

import java.util.UUID;

public class ProductReviewNotFoundException extends RuntimeException {

    public ProductReviewNotFoundException(UUID id) {
        super("No review found with id '" + id + "'");
    }
}
