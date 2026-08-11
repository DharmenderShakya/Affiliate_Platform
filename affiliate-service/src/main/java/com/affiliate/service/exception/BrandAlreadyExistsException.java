package com.affiliate.service.exception;

public class BrandAlreadyExistsException extends RuntimeException {

    public BrandAlreadyExistsException(String slug) {
        super("A brand with slug '" + slug + "' already exists");
    }
}
