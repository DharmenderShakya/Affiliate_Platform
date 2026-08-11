package com.affiliate.service.exception;

import java.util.UUID;

public class ComparisonNotFoundException extends RuntimeException {

    public ComparisonNotFoundException(UUID id) {
        super("No comparison found with id '" + id + "'");
    }

    public ComparisonNotFoundException(String slug) {
        super("No comparison found with slug '" + slug + "'");
    }
}
