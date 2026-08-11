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
public class OpenAiCompletionProvider implements AiCompletionProvider {

    private static final String API_URL = "https://api.openai.com/v1/chat/completions";

    private final RestClient restClient;

    public OpenAiCompletionProvider(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Override
    public AiProviderType getProviderType() {
        return AiProviderType.OPENAI;
    }

    @Override
    public AiCompletionResult generateCompletion(AiProvider providerConfig, String prompt) {
        OpenAiRequest requestBody = new OpenAiRequest(
                providerConfig.getModel(),
                List.of(new OpenAiMessage("user", prompt)),
                providerConfig.getMaxTokens(),
                providerConfig.getTemperature().doubleValue()
        );

        try {
            OpenAiResponse response = restClient.post()
                    .uri(API_URL)
                    .header("Authorization", "Bearer " + providerConfig.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(OpenAiResponse.class);

            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new AiProviderException("OpenAI API returned an empty response");
            }

            String text = response.choices().get(0).message().content();
            Integer tokensUsed = response.usage() != null ? response.usage().totalTokens() : null;

            return new AiCompletionResult(text, tokensUsed);
        } catch (RestClientException ex) {
            throw new AiProviderException("OpenAI API call failed: " + ex.getMessage(), ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record OpenAiRequest(
            String model,
            List<OpenAiMessage> messages,
            @JsonProperty("max_tokens") int maxTokens,
            double temperature) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record OpenAiMessage(String role, String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record OpenAiResponse(List<OpenAiChoice> choices, OpenAiUsage usage) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record OpenAiChoice(OpenAiMessage message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record OpenAiUsage(@JsonProperty("total_tokens") int totalTokens) {
    }
}
