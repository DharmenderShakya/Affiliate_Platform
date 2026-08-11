package com.affiliate.service.exception;

public class NoDefaultAiProviderException extends RuntimeException {

    public NoDefaultAiProviderException() {
        super("No aiProviderId was supplied and no default AI provider is configured");
    }
}
