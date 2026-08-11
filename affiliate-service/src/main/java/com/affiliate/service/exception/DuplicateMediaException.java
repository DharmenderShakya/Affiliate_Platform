package com.affiliate.service.exception;

import java.util.UUID;

public class DuplicateMediaException extends RuntimeException {

    public DuplicateMediaException(UUID existingMediaId) {
        super("An identical file has already been uploaded (media id '" + existingMediaId + "')");
    }
}
