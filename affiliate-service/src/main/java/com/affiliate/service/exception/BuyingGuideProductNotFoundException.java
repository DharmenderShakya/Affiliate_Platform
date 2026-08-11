package com.affiliate.service.exception;

import java.util.UUID;

public class BuyingGuideProductNotFoundException extends RuntimeException {

    public BuyingGuideProductNotFoundException(UUID id) {
        super("No buying guide product recommendation found with id '" + id + "'");
    }
}
