package com.affiliate.service.service;

import com.affiliate.service.entity.AiProvider;
import com.affiliate.service.entity.AiProviderType;

/**
 * Strategy interface: one implementation per external AI vendor. AiServiceImpl
 * depends only on this contract, so switching (or adding) providers never
 * requires touching the orchestration/business logic in AiServiceImpl.
 */
public interface AiCompletionProvider {

    AiProviderType getProviderType();

    AiCompletionResult generateCompletion(AiProvider providerConfig, String prompt);
}
