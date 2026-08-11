package com.affiliate.service.exception;

import java.util.UUID;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(UUID categoryId) {
        super("No category found with id '" + categoryId + "'");
    }

    public CategoryNotFoundException(String slug) {
        super("No category found with slug '" + slug + "'");
    }
}
