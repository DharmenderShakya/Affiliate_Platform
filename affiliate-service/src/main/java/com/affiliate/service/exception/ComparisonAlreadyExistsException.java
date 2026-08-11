package com.affiliate.service.exception;

public class ComparisonAlreadyExistsException extends RuntimeException {

    public ComparisonAlreadyExistsException(String slug) {
        super("A comparison with slug '" + slug + "' already exists");
    }
}
