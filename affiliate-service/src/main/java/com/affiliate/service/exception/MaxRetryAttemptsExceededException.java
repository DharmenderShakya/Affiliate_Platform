package com.affiliate.service.exception;

import java.util.UUID;

public class MaxRetryAttemptsExceededException extends RuntimeException {

    public MaxRetryAttemptsExceededException(UUID id, int maxAttempts) {
        super("Generation request '" + id + "' has already reached the maximum of " + maxAttempts + " retry attempts");
    }
}
