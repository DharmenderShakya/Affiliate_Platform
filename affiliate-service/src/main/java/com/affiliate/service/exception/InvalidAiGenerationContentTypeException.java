package com.affiliate.service.exception;

import com.affiliate.service.entity.AiContentType;

import java.util.UUID;

public class InvalidAiGenerationContentTypeException extends RuntimeException {

    public InvalidAiGenerationContentTypeException(UUID generationRequestId, AiContentType actual, AiContentType expected) {
        super("AI generation request '" + generationRequestId + "' has content type " + actual
                + ", expected " + expected);
    }
}
