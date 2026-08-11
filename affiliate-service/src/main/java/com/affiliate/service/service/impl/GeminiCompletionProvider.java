package com.affiliate.service.service.impl;

import com.affiliate.service.entity.AiProvider;
import com.affiliate.service.entity.AiProviderType;
import com.affiliate.service.exception.AiProviderException;
import com.affiliate.service.service.AiCompletionProvider;
import com.affiliate.service.service.AiCompletionResult;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class GeminiCompletionProvider implements AiCompletionProvider {

    private static final String API_URL_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private final RestClient restClient;

    public GeminiCompletionProvider(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    @Override
    public AiProviderType getProviderType() {
        return AiProviderType.GOOGLE;
    }

    @Override
    public AiCompletionResult generateCompletion(AiProvider providerConfig, String prompt) {
        String url = API_URL_TEMPLATE.formatted(providerConfig.getModel(), providerConfig.getApiKey());

        GeminiRequest requestBody = new GeminiRequest(
                List.of(new GeminiContent(List.of(new GeminiPart(prompt)))),
                new GeminiGenerationConfig(providerConfig.getMaxTokens(), providerConfig.getTemperature().doubleValue())
        );

        try {
            GeminiResponse response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(GeminiResponse.class);

            if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
                throw new AiProviderException("Gemini API returned an empty response");
            }

            String text = response.candidates().get(0).content().parts().get(0).text();
            Integer tokensUsed = response.usageMetadata() != null
                    ? response.usageMetadata().totalTokenCount()
                    : null;

            return new AiCompletionResult(text, tokensUsed);
        } catch (RestClientException ex) {
            throw new AiProviderException("Gemini API call failed: " + ex.getMessage(), ex);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiRequest(List<GeminiContent> contents, GeminiGenerationConfig generationConfig) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiContent(List<GeminiPart> parts) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiPart(String text) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiGenerationConfig(int maxOutputTokens, double temperature) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiResponse(List<GeminiCandidate> candidates, GeminiUsageMetadata usageMetadata) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiCandidate(GeminiContent content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GeminiUsageMetadata(int totalTokenCount) {
    }
}
