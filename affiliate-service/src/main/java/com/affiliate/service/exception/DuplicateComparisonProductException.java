package com.affiliate.service.exception;

import java.util.UUID;

public class DuplicateComparisonProductException extends RuntimeException {

    public DuplicateComparisonProductException(UUID comparisonId, UUID productId) {
        super("Product '" + productId + "' is already included in comparison '" + comparisonId + "'");
    }
}
