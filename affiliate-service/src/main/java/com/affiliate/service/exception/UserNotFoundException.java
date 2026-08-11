package com.affiliate.service.exception;

import java.util.UUID;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(UUID userId) {
        super("No user found with id '" + userId + "'");
    }
}
