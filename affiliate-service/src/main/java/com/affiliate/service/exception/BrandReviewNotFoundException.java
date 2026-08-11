package com.affiliate.service.exception;

import java.util.UUID;

public class BrandReviewNotFoundException extends RuntimeException {

    public BrandReviewNotFoundException(UUID id) {
        super("No review found with id '" + id + "'");
    }
}
