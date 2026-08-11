package com.affiliate.service.exception;

import java.util.UUID;

public class TagNotFoundException extends RuntimeException {

    public TagNotFoundException(UUID id) {
        super("No tag found with id '" + id + "'");
    }

    public TagNotFoundException(String slug) {
        super("No tag found with slug '" + slug + "'");
    }
}
