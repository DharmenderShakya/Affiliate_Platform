package com.affiliate.service.service.impl;

import com.affiliate.service.entity.AiProviderType;
import com.affiliate.service.exception.UnsupportedAiProviderException;
import com.affiliate.service.service.AiCompletionProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// Resolves the AiCompletionProvider strategy for a given AiProviderType.
// Spring collects every AiCompletionProvider bean automatically; adding a
// new vendor is just adding a new @Component implementation - nothing here
// or in AiServiceImpl needs to change.
@Component
public class AiCompletionProviderFactory {

    private final Map<AiProviderType, AiCompletionProvider> providersByType;

    public AiCompletionProviderFactory(List<AiCompletionProvider> providers) {
        this.providersByType = providers.stream()
                .collect(Collectors.toMap(AiCompletionProvider::getProviderType, Function.identity()));
    }

    public AiCompletionProvider resolve(AiProviderType providerType) {
        AiCompletionProvider provider = providersByType.get(providerType);
        if (provider == null) {
            throw new UnsupportedAiProviderException(providerType);
        }
        return provider;
    }
}
