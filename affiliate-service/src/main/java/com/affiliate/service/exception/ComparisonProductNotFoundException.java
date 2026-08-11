package com.affiliate.service.exception;

import java.util.UUID;

public class ComparisonProductNotFoundException extends RuntimeException {

    public ComparisonProductNotFoundException(UUID id) {
        super("No comparison product found with id '" + id + "'");
    }
}
