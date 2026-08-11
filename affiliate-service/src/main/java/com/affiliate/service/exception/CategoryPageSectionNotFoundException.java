package com.affiliate.service.exception;

import java.util.UUID;

public class CategoryPageSectionNotFoundException extends RuntimeException {

    public CategoryPageSectionNotFoundException(UUID id) {
        super("No category page section found with id '" + id + "'");
    }
}
