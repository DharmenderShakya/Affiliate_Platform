package com.affiliate.service.exception;

import java.util.UUID;

public class DuplicateBuyingGuideProductException extends RuntimeException {

    public DuplicateBuyingGuideProductException(UUID guideId, UUID productId) {
        super("Product '" + productId + "' is already recommended in buying guide '" + guideId + "'");
    }
}
