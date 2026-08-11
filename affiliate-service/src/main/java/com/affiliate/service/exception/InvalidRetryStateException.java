package com.affiliate.service.exception;

import com.affiliate.service.entity.AiGenerationStatus;

import java.util.UUID;

public class InvalidRetryStateException extends RuntimeException {

    public InvalidRetryStateException(UUID id, AiGenerationStatus status) {
        super("Generation request '" + id + "' is not retryable in status " + status + " (only FAILED requests can be retried)");
    }
}
