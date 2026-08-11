package com.affiliate.service.exception;

import java.util.List;

public class InvalidSeoMetadataException extends RuntimeException {

    public InvalidSeoMetadataException(List<String> errors) {
        super("Invalid SEO metadata: " + String.join("; ", errors));
    }
}
