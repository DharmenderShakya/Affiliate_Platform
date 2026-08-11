package com.affiliate.service.exception;

import java.util.UUID;

public class BuyingGuideNotFoundException extends RuntimeException {

    public BuyingGuideNotFoundException(UUID id) {
        super("No buying guide found with id '" + id + "'");
    }

    public BuyingGuideNotFoundException(String slug) {
        super("No buying guide found with slug '" + slug + "'");
    }
}
