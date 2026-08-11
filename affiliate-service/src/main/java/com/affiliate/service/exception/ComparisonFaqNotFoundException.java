package com.affiliate.service.exception;

import java.util.UUID;

public class ComparisonFaqNotFoundException extends RuntimeException {

    public ComparisonFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
