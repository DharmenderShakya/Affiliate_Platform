package com.affiliate.service.exception;

import java.util.UUID;

public class ProductRatingBreakdownNotFoundException extends RuntimeException {

    public ProductRatingBreakdownNotFoundException(UUID id) {
        super("No rating breakdown entry found with id '" + id + "'");
    }
}
