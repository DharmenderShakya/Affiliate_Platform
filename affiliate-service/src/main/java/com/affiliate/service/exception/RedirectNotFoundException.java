package com.affiliate.service.exception;

import java.util.UUID;

public class RedirectNotFoundException extends RuntimeException {

    public RedirectNotFoundException(UUID id) {
        super("No redirect found with id '" + id + "'");
    }

    public RedirectNotFoundException(String sourcePath) {
        super("No active redirect found for source path '" + sourcePath + "'");
    }
}
