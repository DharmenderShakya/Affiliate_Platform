package com.affiliate.service.exception;

public class PromptTemplateAlreadyExistsException extends RuntimeException {

    public PromptTemplateAlreadyExistsException(String name) {
        super("A prompt template with name '" + name + "' already exists");
    }
}
