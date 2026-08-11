package com.affiliate.service.exception;

public class InvalidRedirectException extends RuntimeException {

    public InvalidRedirectException(String message) {
        super(message);
    }
}
