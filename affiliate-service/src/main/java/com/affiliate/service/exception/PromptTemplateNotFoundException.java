package com.affiliate.service.exception;

import java.util.UUID;

public class PromptTemplateNotFoundException extends RuntimeException {

    public PromptTemplateNotFoundException(UUID id) {
        super("No prompt template found with id '" + id + "'");
    }
}
