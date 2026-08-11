package com.affiliate.service.exception;

public class MediaFolderAlreadyExistsException extends RuntimeException {

    public MediaFolderAlreadyExistsException(String folderPath) {
        super("A media folder already exists at path '" + folderPath + "'");
    }
}
