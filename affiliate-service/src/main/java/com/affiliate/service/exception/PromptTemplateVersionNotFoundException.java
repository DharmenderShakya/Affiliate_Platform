package com.affiliate.service.exception;

import java.util.UUID;

public class PromptTemplateVersionNotFoundException extends RuntimeException {

    public PromptTemplateVersionNotFoundException(UUID templateId, int versionNumber) {
        super("No version " + versionNumber + " found for prompt template '" + templateId + "'");
    }
}
