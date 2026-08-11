package com.affiliate.service.exception;

import java.util.UUID;

public class MediaNotFoundException extends RuntimeException {

    public MediaNotFoundException(UUID id) {
        super("No media found with id '" + id + "'");
    }
}
