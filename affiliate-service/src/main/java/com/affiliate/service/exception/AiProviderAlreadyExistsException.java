package com.affiliate.service.exception;

public class AiProviderAlreadyExistsException extends RuntimeException {

    public AiProviderAlreadyExistsException(String name) {
        super("An AI provider with name '" + name + "' already exists");
    }
}
