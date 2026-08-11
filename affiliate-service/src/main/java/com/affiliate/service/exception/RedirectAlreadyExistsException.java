package com.affiliate.service.exception;

public class RedirectAlreadyExistsException extends RuntimeException {

    public RedirectAlreadyExistsException(String sourcePath) {
        super("A redirect already exists for source path '" + sourcePath + "'");
    }
}
