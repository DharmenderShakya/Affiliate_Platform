package com.affiliate.service.exception;

import com.affiliate.service.entity.StorageProvider;

public class UnsupportedStorageProviderException extends RuntimeException {

    public UnsupportedStorageProviderException(StorageProvider providerType) {
        super("No storage provider registered for type '" + providerType + "'");
    }
}
