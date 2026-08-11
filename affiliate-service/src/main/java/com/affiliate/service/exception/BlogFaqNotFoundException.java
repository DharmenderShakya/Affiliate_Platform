package com.affiliate.service.exception;

import java.util.UUID;

public class BlogFaqNotFoundException extends RuntimeException {

    public BlogFaqNotFoundException(UUID id) {
        super("No FAQ found with id '" + id + "'");
    }
}
