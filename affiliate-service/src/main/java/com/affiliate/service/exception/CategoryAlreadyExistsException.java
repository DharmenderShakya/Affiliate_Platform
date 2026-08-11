package com.affiliate.service.exception;

public class CategoryAlreadyExistsException extends RuntimeException {

    public CategoryAlreadyExistsException(String slug) {
        super("A category with slug '" + slug + "' already exists");
    }
}
