package com.affiliate.service.exception;

public class BuyingGuideAlreadyExistsException extends RuntimeException {

    public BuyingGuideAlreadyExistsException(String slug) {
        super("A buying guide with slug '" + slug + "' already exists");
    }
}
