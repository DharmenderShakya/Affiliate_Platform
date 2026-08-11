package com.affiliate.service.exception;

public class MediaFolderNotFoundException extends RuntimeException {

    public MediaFolderNotFoundException(Long id) {
        super("No media folder found with id '" + id + "'");
    }
}
