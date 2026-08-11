package com.affiliate.service.exception;

import java.util.UUID;

public class AiProviderNotFoundException extends RuntimeException {

    public AiProviderNotFoundException(UUID id) {
        super("No AI provider found with id '" + id + "'");
    }
}
