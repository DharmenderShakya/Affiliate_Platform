package com.affiliate.service.service.impl;

import com.affiliate.service.entity.StorageProvider;
import com.affiliate.service.exception.UnsupportedStorageProviderException;
import com.affiliate.service.service.FileStorageProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// Resolves the FileStorageProvider strategy for a given StorageProvider type.
// Spring collects every FileStorageProvider bean automatically; adding a new
// backend is just adding a new @Component implementation - nothing here or
// in MediaServiceImpl needs to change.
@Component
public class FileStorageProviderFactory {

    private final Map<StorageProvider, FileStorageProvider> providersByType;

    public FileStorageProviderFactory(List<FileStorageProvider> providers) {
        this.providersByType = providers.stream()
                .collect(Collectors.toMap(FileStorageProvider::getProviderType, Function.identity()));
    }

    public FileStorageProvider resolve(StorageProvider providerType) {
        FileStorageProvider provider = providersByType.get(providerType);
        if (provider == null) {
            throw new UnsupportedStorageProviderException(providerType);
        }
        return provider;
    }
}
