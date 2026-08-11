package com.affiliate.service.exception;

import java.util.UUID;

public class AiGenerationRequestNotFoundException extends RuntimeException {

    public AiGenerationRequestNotFoundException(UUID id) {
        super("No AI generation request found with id '" + id + "'");
    }
}
