package com.affiliate.service.controller;

import com.affiliate.service.dto.request.AiGenerateContentRequest;
import com.affiliate.service.dto.request.AiPromptRequest;
import com.affiliate.service.dto.request.TokenUsageReportRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.AiProviderHealthCheckResponse;
import com.affiliate.service.dto.response.AiProviderResponse;
import com.affiliate.service.dto.response.AiUsageStatisticsResponse;
import com.affiliate.service.dto.response.TokenUsageReportResponse;
import com.affiliate.service.entity.AiContentType;
import com.affiliate.service.entity.AiGenerationStatus;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.AiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Tag(name = "AI", description = "AI-assisted content generation, provider management, usage reporting, and ops")
public class AiController {

    private final AiService aiService;

    @PostMapping("/generate-blog-article")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate blog article content",
            description = "Generates AI content of type BLOG_ARTICLE. This only produces the raw content - it does "
                    + "not create a BlogArticle. Use POST /blog-articles/from-ai with the returned generation id to "
                    + "turn a COMPLETED result into an actual draft article. A generation failure (upstream "
                    + "provider error) is not returned as an HTTP error - it's recorded on the response with "
                    + "status FAILED and an errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateBlogArticle(@Valid @RequestBody AiPromptRequest request,
                                                                             @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.BLOG_ARTICLE, request, principal));
    }

    @PostMapping("/generate-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a product review",
            description = "Generates AI content of type PRODUCT_REVIEW. A generation failure (upstream provider "
                    + "error) is not returned as an HTTP error - it's recorded on the response with status FAILED "
                    + "and an errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateReview(@Valid @RequestBody AiPromptRequest request,
                                                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.PRODUCT_REVIEW, request, principal));
    }

    @PostMapping("/generate-description")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a product description",
            description = "Generates AI content of type PRODUCT_DESCRIPTION. A generation failure (upstream "
                    + "provider error) is not returned as an HTTP error - it's recorded on the response with "
                    + "status FAILED and an errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateDescription(@Valid @RequestBody AiPromptRequest request,
                                                                             @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.PRODUCT_DESCRIPTION, request, principal));
    }

    @PostMapping("/generate-buying-guide")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a buying guide",
            description = "Generates AI content of type BUYING_GUIDE. A generation failure (upstream provider "
                    + "error) is not returned as an HTTP error - it's recorded on the response with status FAILED "
                    + "and an errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateBuyingGuide(@Valid @RequestBody AiPromptRequest request,
                                                                             @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.BUYING_GUIDE, request, principal));
    }

    @PostMapping("/generate-comparison")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a product comparison",
            description = "Generates AI content of type COMPARISON. A generation failure (upstream provider "
                    + "error) is not returned as an HTTP error - it's recorded on the response with status FAILED "
                    + "and an errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateComparison(@Valid @RequestBody AiPromptRequest request,
                                                                            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.COMPARISON, request, principal));
    }

    @PostMapping("/generate-seo")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate SEO metadata",
            description = "Generates AI content of type SEO_META. A generation failure (upstream provider error) "
                    + "is not returned as an HTTP error - it's recorded on the response with status FAILED and an "
                    + "errorMessage.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Validation failed, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateSeo(@Valid @RequestBody AiPromptRequest request,
                                                                     @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(generate(AiContentType.SEO_META, request, principal));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List AI generation history",
            description = "Paginated log of generation requests, most recent first. All filters are optional and combine.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "History returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<AiGenerationRequestResponse>> getHistory(
            @Parameter(description = "Filter by status") @RequestParam(required = false) AiGenerationStatus status,
            @Parameter(description = "Filter by content type") @RequestParam(required = false) AiContentType contentType,
            @Parameter(description = "Filter by AI provider id") @RequestParam(required = false) UUID providerId,
            @Parameter(description = "Only requests created on/after this instant")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @Parameter(description = "Only requests created on/before this instant")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(
                aiService.getGenerationHistory(status, contentType, providerId, startDate, endDate, pageable));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "AI usage statistics",
            description = "Overall counts by status, total tokens used, success rate, and breakdowns by content "
                    + "type and provider.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistics returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<AiUsageStatisticsResponse> getStatistics() {
        return ResponseEntity.ok(aiService.getUsageStatistics());
    }

    @GetMapping("/reports/token-usage")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Token usage report",
            description = "Total/average token consumption over an optional date range, filterable by AI provider "
                    + "and content type, broken down by provider and content type.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Report returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<TokenUsageReportResponse> getTokenUsageReport(
            @Parameter(description = "Only requests created on/after this instant")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @Parameter(description = "Only requests created on/before this instant")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @Parameter(description = "Filter by AI provider id") @RequestParam(required = false) UUID providerId,
            @Parameter(description = "Filter by content type") @RequestParam(required = false) AiContentType contentType) {
        TokenUsageReportRequest request = new TokenUsageReportRequest(startDate, endDate, providerId, contentType);
        return ResponseEntity.ok(aiService.getTokenUsageReport(request));
    }

    @GetMapping("/error-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List AI generation error logs",
            description = "Paginated log of every FAILED generation request (regardless of retry eligibility), "
                    + "most recent first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Error logs returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<AiGenerationRequestResponse>> getErrorLogs(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(aiService.getErrorLogs(pageable));
    }

    @GetMapping("/retry-queue")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List retry-eligible failed requests",
            description = "Paginated log of FAILED requests that have not yet exhausted their retry attempts.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Retry queue returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<AiGenerationRequestResponse>> getRetryQueue(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(aiService.getRetryQueue(pageable));
    }

    @PostMapping("/retry-queue/{id}/retry")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Retry a failed generation request",
            description = "Re-attempts generation in place using the original prompt/provider, up to 3 total "
                    + "attempts. A repeated failure is recorded as FAILED again, not thrown as an HTTP error.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Retry attempted (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "Request is not currently in FAILED status"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Generation request not found"),
            @ApiResponse(responseCode = "409", description = "Maximum retry attempts already reached")
    })
    public ResponseEntity<AiGenerationRequestResponse> retry(@Parameter(description = "Generation request id")
                                                               @PathVariable UUID id) {
        return ResponseEntity.ok(aiService.retryGeneration(id));
    }

    @GetMapping("/providers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List configured AI providers",
            description = "Returns every configured AI provider. apiKey is never returned raw - only a masked form.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Providers returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<AiProviderResponse>> getProviders() {
        return ResponseEntity.ok(aiService.getAllProviders());
    }

    @GetMapping("/providers/health")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Health check every active AI provider",
            description = "Makes a minimal real completion call through each active provider to verify "
                    + "connectivity and credentials. This incurs each vendor's normal per-request cost.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Health check results returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<AiProviderHealthCheckResponse>> checkAllProvidersHealth() {
        return ResponseEntity.ok(aiService.checkAllProvidersHealth());
    }

    @GetMapping("/providers/{id}/health")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN')")
    @Operation(summary = "Health check a single AI provider",
            description = "Makes a minimal real completion call through the provider to verify connectivity and "
                    + "credentials. This incurs the vendor's normal per-request cost.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Health check result returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "AI provider not found")
    })
    public ResponseEntity<AiProviderHealthCheckResponse> checkProviderHealth(
            @Parameter(description = "AI provider id") @PathVariable UUID id) {
        return ResponseEntity.ok(aiService.checkProviderHealth(id));
    }

    private AiGenerationRequestResponse generate(AiContentType contentType, AiPromptRequest request,
                                                   UserPrincipal principal) {
        AiGenerateContentRequest generateRequest = new AiGenerateContentRequest(
                contentType, request.referenceId(), request.prompt(), request.aiProviderId());
        return aiService.generateContent(generateRequest, principal.getId());
    }
}
