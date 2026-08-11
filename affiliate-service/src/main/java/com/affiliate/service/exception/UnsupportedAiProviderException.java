package com.affiliate.service.exception;

import com.affiliate.service.entity.AiProviderType;

public class UnsupportedAiProviderException extends RuntimeException {

    public UnsupportedAiProviderException(AiProviderType providerType) {
        super("No AI completion provider registered for type '" + providerType + "'");
    }
}
