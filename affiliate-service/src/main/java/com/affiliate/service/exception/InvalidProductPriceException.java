package com.affiliate.service.exception;

public class InvalidProductPriceException extends RuntimeException {

    public InvalidProductPriceException(String message) {
        super(message);
    }
}
