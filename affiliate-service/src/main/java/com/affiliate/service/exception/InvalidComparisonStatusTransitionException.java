package com.affiliate.service.exception;

import com.affiliate.service.entity.ComparisonStatus;

import java.util.UUID;

public class InvalidComparisonStatusTransitionException extends RuntimeException {

    public InvalidComparisonStatusTransitionException(UUID id, ComparisonStatus currentStatus, ComparisonStatus targetStatus) {
        super("Comparison '" + id + "' cannot transition from " + currentStatus + " to " + targetStatus);
    }
}
