package com.affiliate.service.exception;

import java.util.UUID;

public class BuyingGuideFaqNotFoundException extends RuntimeException {

    public BuyingGuideFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
