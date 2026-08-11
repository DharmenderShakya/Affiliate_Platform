package com.affiliate.service.controller;

import com.affiliate.service.dto.request.SeoAiGenerationRequest;
import com.affiliate.service.dto.request.SeoMetadataRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.SeoMetadataResponse;
import com.affiliate.service.dto.response.SeoScoreResponse;
import com.affiliate.service.dto.response.SeoValidationResponse;
import com.affiliate.service.entity.SeoEntityType;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.SeoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/seo")
@RequiredArgsConstructor
@Tag(name = "SEO", description = "SEO metadata authoring (meta tags, Open Graph, Twitter cards, canonical URLs), "
        + "AI-assisted generation, sitemap.xml/robots.txt generation, and SEO scoring/validation/duplicate-detection "
        + "utilities")
public class SeoController {

    private final SeoService seoService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create SEO metadata",
            description = "Creates a metadata record for a product/category/brand/blog article/buying guide/"
                    + "comparison, or a CUSTOM_PAGE. If urlPath is omitted, one is generated from the linked "
                    + "entity's title/slug and made unique automatically (not applicable to CUSTOM_PAGE, which "
                    + "requires an explicit urlPath). If canonicalUrl is omitted, it is derived from the "
                    + "configured base URL and the final urlPath.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "SEO metadata created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Referenced entity not found"),
            @ApiResponse(responseCode = "409", description = "SEO metadata already exists for this entity or urlPath")
    })
    public ResponseEntity<SeoMetadataResponse> createMetadata(@Valid @RequestBody SeoMetadataRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(seoService.createMetadata(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update SEO metadata",
            description = "Replaces a metadata record's fields. If urlPath is omitted, the existing urlPath is "
                    + "kept. If canonicalUrl is omitted, it is regenerated from the configured base URL and the "
                    + "effective urlPath.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SEO metadata updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "SEO metadata or referenced entity not found"),
            @ApiResponse(responseCode = "409", description = "SEO metadata already exists for this entity or urlPath")
    })
    public ResponseEntity<SeoMetadataResponse> updateMetadata(@Parameter(description = "SEO metadata id") @PathVariable UUID id,
                                                                @Valid @RequestBody SeoMetadataRequest request) {
        return ResponseEntity.ok(seoService.updateMetadata(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get SEO metadata by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SEO metadata found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "SEO metadata not found")
    })
    public ResponseEntity<SeoMetadataResponse> getMetadata(@Parameter(description = "SEO metadata id") @PathVariable UUID id) {
        return ResponseEntity.ok(seoService.getMetadata(id));
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get SEO metadata by linked entity",
            description = "Looks up the metadata record attached to a specific product/category/brand/blog "
                    + "article/buying guide/comparison via its entity type and id.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SEO metadata found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "SEO metadata not found for this entity")
    })
    public ResponseEntity<SeoMetadataResponse> getMetadataByEntity(
            @Parameter(description = "Entity type") @PathVariable SeoEntityType entityType,
            @Parameter(description = "Entity id") @PathVariable UUID entityId) {
        return ResponseEntity.ok(seoService.getMetadataByEntity(entityType, entityId));
    }

    @PostMapping("/entity/{entityType}/{entityId}/generate-ai")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate SEO metadata with AI",
            description = "Sends the linked entity's title and description/excerpt/content to the configured AI "
                    + "provider to draft a meta title and description. Not supported for CUSTOM_PAGE (no backing "
                    + "entity to summarize). Returns the tracked AiGenerationRequest; nothing is persisted onto "
                    + "the SEO metadata record automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "entityType is CUSTOM_PAGE, or no aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Entity or AI provider not found")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateAiSeo(
            @Parameter(description = "Entity type") @PathVariable SeoEntityType entityType,
            @Parameter(description = "Entity id") @PathVariable UUID entityId,
            @RequestBody(required = false) SeoAiGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        UUID aiProviderId = request != null ? request.aiProviderId() : null;
        return ResponseEntity.ok(seoService.generateAiSeo(entityType, entityId, aiProviderId, principal.getId()));
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Generate sitemap.xml",
            description = "Builds a sitemaps.org-compliant XML sitemap from every active sitemap entry, using the "
                    + "configured base URL. This is an admin preview endpoint (authenticated, under /seo/**); "
                    + "exposing it to crawlers at the domain root is a separate, later concern.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sitemap XML returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<String> generateSitemap() {
        return ResponseEntity.ok(seoService.generateSitemap());
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Generate robots.txt",
            description = "Builds robots.txt content from the configured robots rules, grouped by user-agent, "
                    + "with a trailing Sitemap: directive pointing at the configured base URL. This is an admin "
                    + "preview endpoint (authenticated, under /seo/**); exposing it to crawlers at the domain root "
                    + "is a separate, later concern.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "robots.txt content returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<String> generateRobotsTxt() {
        return ResponseEntity.ok(seoService.generateRobotsTxt());
    }

    @GetMapping("/{id}/score")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Calculate the SEO score for a metadata record",
            description = "Weighted 0-100 score (with an A-F grade) computed from title/description length, "
                    + "canonical URL, indexability, Open Graph/Twitter tag completeness, and keyword presence. "
                    + "The response breaks down every individual check.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Score calculated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "SEO metadata not found")
    })
    public ResponseEntity<SeoScoreResponse> calculateSeoScore(@Parameter(description = "SEO metadata id") @PathVariable UUID id) {
        return ResponseEntity.ok(seoService.calculateSeoScore(id));
    }

    @PostMapping("/validate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Validate SEO metadata before saving",
            description = "Non-persisting preview check. Returns structural errors (e.g. missing urlPath for a "
                    + "CUSTOM_PAGE, missing entityId for a linked entity) separately from advisory warnings (e.g. "
                    + "suboptimal title/description length, missing Open Graph image). valid is true only when "
                    + "errors is empty; create/update reject a request with errors.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Validation result returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<SeoValidationResponse> validateMetadata(@RequestBody SeoMetadataRequest request) {
        return ResponseEntity.ok(seoService.validateMetadata(request));
    }

    @GetMapping("/duplicate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Check for duplicate SEO metadata",
            description = "Returns true if another SEO metadata record (other than excludingId, when given) "
                    + "already exists for the given entity type/id and/or urlPath. Used to pre-flight create/"
                    + "update calls before submitting.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Duplicate check result returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Boolean> isDuplicate(
            @Parameter(description = "Entity type") @RequestParam(required = false) SeoEntityType entityType,
            @Parameter(description = "Entity id") @RequestParam(required = false) UUID entityId,
            @Parameter(description = "URL path") @RequestParam(required = false) String urlPath,
            @Parameter(description = "SEO metadata id to exclude (used when editing an existing record)")
            @RequestParam(required = false) UUID excludingId) {
        return ResponseEntity.ok(seoService.isDuplicate(entityType, entityId, urlPath, excludingId));
    }

    @GetMapping("/slug")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a unique URL path/slug",
            description = "For a linked entity, derives the path from its own slug (or, if title is given, a "
                    + "slugified version of it) prefixed by the entity type's path segment (e.g. /products/...). "
                    + "For CUSTOM_PAGE, title is required and slugified directly. A numeric suffix is appended if "
                    + "needed to keep the result unique among existing SEO metadata urlPaths.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generated URL path returned"),
            @ApiResponse(responseCode = "400", description = "title missing for a CUSTOM_PAGE"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Entity not found")
    })
    public ResponseEntity<String> generateSlug(
            @Parameter(description = "Entity type") @RequestParam SeoEntityType entityType,
            @Parameter(description = "Entity id (not required for CUSTOM_PAGE)") @RequestParam(required = false) UUID entityId,
            @Parameter(description = "Title to slugify instead of the entity's own title/slug (required for CUSTOM_PAGE)")
            @RequestParam(required = false) String title) {
        return ResponseEntity.ok(seoService.generateSlug(entityType, entityId, title));
    }

    @GetMapping("/canonical-url")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a canonical URL",
            description = "Joins the configured base URL with the given urlPath.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generated canonical URL returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<String> generateCanonicalUrl(
            @Parameter(description = "URL path") @RequestParam String urlPath) {
        return ResponseEntity.ok(seoService.generateCanonicalUrl(urlPath));
    }
}
