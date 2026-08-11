package com.affiliate.service.service.impl;

import com.affiliate.service.entity.AiProvider;
import com.affiliate.service.entity.AiProviderType;
import com.affiliate.service.exception.AiProviderException;
import com.affiliate.service.service.AiCompletionProvider;
import com.affiliate.service.service.AiCompletionResult;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class ClaudeCompletionProvider implements AiCompletionProvider {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String ANTHROPIC_VERSION = "2023-06-01";

    private final RestClient restClient;

    public ClaudeCompletionProvider(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Override
    public AiProviderType getProviderType() {
        return AiProviderType.ANTHROPIC;
    }

    @Override
    public AiCompletionResult generateCompletion(AiProvider providerConfig, String prompt) {
        ClaudeRequest requestBody = new ClaudeRequest(
                providerConfig.getModel(),
                providerConfig.getMaxTokens(),
                providerConfig.getTemperature().doubleValue(),
                List.of(new ClaudeMessage("user", prompt))
        );

        try {
            ClaudeResponse response = restClient.post()
                    .uri(API_URL)
                    .header("x-api-key", providerConfig.getApiKey())
                    .header("anthropic-version", ANTHROPIC_VERSION)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(ClaudeResponse.class);

            if (response == null || response.content() == null || response.content().isEmpty()) {
                throw new AiProviderException("Claude API returned an empty response");
            }

            String text = response.content().get(0).text();
            Integer tokensUsed = response.usage() != null
                    ? response.usage().inputTokens() + response.usage().outputTokens()
                    : null;

            return new AiCompletionResult(text, tokensUsed);
        } catch (RestClientException ex) {
            throw new AiProviderException("Claude API call failed: " + ex.getMessage(), ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ClaudeRequest(
            String model,
            @JsonProperty("max_tokens") int maxTokens,
            double temperature,
            List<ClaudeMessage> messages) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ClaudeMessage(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ClaudeResponse(List<ClaudeContentBlock> content, ClaudeUsage usage) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ClaudeContentBlock(String type, String text) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ClaudeUsage(
            @JsonProperty("input_tokens") int inputTokens,
            @JsonProperty("output_tokens") int outputTokens) {
    }
}
