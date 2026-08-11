package com.affiliate.service.exception;

import java.util.UUID;

public class ComparisonSectionNotFoundException extends RuntimeException {

    public ComparisonSectionNotFoundException(UUID id) {
        super("No comparison section found with id '" + id + "'");
    }
}
