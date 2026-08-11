package com.affiliate.service.exception;

import java.util.UUID;

public class BuyingGuideSectionNotFoundException extends RuntimeException {

    public BuyingGuideSectionNotFoundException(UUID id) {
        super("No buying guide section found with id '" + id + "'");
    }
}
