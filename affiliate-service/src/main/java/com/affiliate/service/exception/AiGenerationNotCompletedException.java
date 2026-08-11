package com.affiliate.service.exception;

import com.affiliate.service.entity.AiGenerationStatus;

import java.util.UUID;

public class AiGenerationNotCompletedException extends RuntimeException {

    public AiGenerationNotCompletedException(UUID generationRequestId, AiGenerationStatus status) {
        super("AI generation request '" + generationRequestId + "' is not COMPLETED (current status: " + status + ")");
    }
}
