package com.affiliate.service.exception;

import java.util.UUID;

public class CategoryFaqNotFoundException extends RuntimeException {

    public CategoryFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
