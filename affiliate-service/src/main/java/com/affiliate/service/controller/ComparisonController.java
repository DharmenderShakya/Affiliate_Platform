package com.affiliate.service.controller;

import com.affiliate.service.dto.request.ComparisonFaqGenerationRequest;
import com.affiliate.service.dto.request.ComparisonFaqRequest;
import com.affiliate.service.dto.request.ComparisonFromAiRequest;
import com.affiliate.service.dto.request.ComparisonProductRequest;
import com.affiliate.service.dto.request.ComparisonProsConsGenerationRequest;
import com.affiliate.service.dto.request.ComparisonRequest;
import com.affiliate.service.dto.request.ComparisonSchedulePublicationRequest;
import com.affiliate.service.dto.request.ComparisonSearchRequest;
import com.affiliate.service.dto.request.ComparisonSectionRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.ComparisonFaqResponse;
import com.affiliate.service.dto.response.ComparisonResponse;
import com.affiliate.service.dto.response.ComparisonSectionResponse;
import com.affiliate.service.dto.response.ComparisonWinnerResponse;
import com.affiliate.service.dto.response.SchemaOrgComparisonResponse;
import com.affiliate.service.entity.ComparisonStatus;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.ComparisonFaqService;
import com.affiliate.service.service.ComparisonSectionService;
import com.affiliate.service.service.ComparisonService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/comparisons")
@RequiredArgsConstructor
@Tag(name = "Comparisons", description = "Product comparison authoring workflow (draft, review, publish, schedule), "
        + "compared-product management, and algorithmic winner calculation")
public class ComparisonController {

    private final ComparisonService comparisonService;
    private final ComparisonFaqService comparisonFaqService;
    private final ComparisonSectionService comparisonSectionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a comparison",
            description = "Creates a new comparison in DRAFT status. If slug is omitted, it is generated from the "
                    + "title and made unique automatically. The author is taken from the authenticated caller. "
                    + "Compared products are added separately via POST /comparisons/{id}/products.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Comparison created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Referenced category or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<ComparisonResponse> create(@Valid @RequestBody ComparisonRequest request,
                                                      @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comparisonService.create(request, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a comparison",
            description = "Replaces a comparison's content fields. Workflow status and compared products are never "
                    + "affected - use the dedicated draft/submit-for-review/publish/schedule and /products endpoints for those.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<ComparisonResponse> update(@Parameter(description = "Comparison id") @PathVariable UUID id,
                                                      @Valid @RequestBody ComparisonRequest request) {
        return ResponseEntity.ok(comparisonService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a comparison", description = "Also deletes its compared-product entries, attributes, and attribute values.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Comparison deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        comparisonService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a comparison by id",
            description = "Response includes the algorithmically-calculated winner (highest-rated compared product; "
                    + "ties broken by lowest effective price, then display order). winnerProductId is null when no "
                    + "compared product has a rating.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> getById(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a comparison by slug")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> getBySlug(@Parameter(description = "Comparison slug") @PathVariable String slug) {
        return ResponseEntity.ok(comparisonService.getBySlug(slug));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Search/list comparisons",
            description = "Paginated, filterable listing. All filters are optional and combine; keyword matches "
                    + "title/excerpt/content.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparisons returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ComparisonResponse>> search(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by category id") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by tag id") @RequestParam(required = false) UUID tagId,
            @Parameter(description = "Filter by author id") @RequestParam(required = false) UUID authorId,
            @Parameter(description = "Filter by workflow status") @RequestParam(required = false) ComparisonStatus status,
            @Parameter(description = "Filter by featured state") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Filter by AI-generated state") @RequestParam(required = false) Boolean aiGenerated,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        ComparisonSearchRequest criteria =
                new ComparisonSearchRequest(keyword, categoryId, tagId, authorId, status, featured, aiGenerated);
        return ResponseEntity.ok(comparisonService.search(criteria, pageable));
    }

    @PutMapping("/{id}/draft")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Save a comparison as a draft",
            description = "Updates content and forces status back to DRAFT, regardless of the comparison's current "
                    + "status (e.g. pulling an in-review or scheduled comparison back for further edits).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Draft saved"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<ComparisonResponse> saveDraft(@Parameter(description = "Comparison id") @PathVariable UUID id,
                                                         @Valid @RequestBody ComparisonRequest request) {
        return ResponseEntity.ok(comparisonService.saveDraft(id, request));
    }

    @PatchMapping("/{id}/submit-for-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Submit a comparison for review", description = "Only valid from DRAFT status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison submitted for review"),
            @ApiResponse(responseCode = "400", description = "Comparison is not currently in DRAFT status"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> submitForReview(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.submitForReview(id));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Publish a comparison",
            description = "Valid from DRAFT, IN_REVIEW, or SCHEDULED. Stamps publishedAt and clears any pending schedule.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison published"),
            @ApiResponse(responseCode = "400", description = "Comparison is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> publish(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.publish(id));
    }

    @PatchMapping("/{id}/schedule")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Schedule a comparison for future publication",
            description = "Sets status to SCHEDULED with the given future publish time. A background task publishes "
                    + "it automatically once due. Not valid once the comparison is already PUBLISHED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison scheduled"),
            @ApiResponse(responseCode = "400", description = "Validation failed (scheduledPublishAt must be in the future), or comparison is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> schedulePublication(
            @Parameter(description = "Comparison id") @PathVariable UUID id,
            @Valid @RequestBody ComparisonSchedulePublicationRequest request) {
        return ResponseEntity.ok(comparisonService.schedulePublication(id, request));
    }

    @PostMapping("/{id}/products")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a compared product",
            description = "Adds a product to the comparison with an optional display order, highlight label (e.g. "
                    + "\"Best Value\"), and note. A product cannot be added twice to the same comparison.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product added"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison or product not found"),
            @ApiResponse(responseCode = "409", description = "Product is already included in this comparison")
    })
    public ResponseEntity<ComparisonResponse> addProduct(@Parameter(description = "Comparison id") @PathVariable UUID id,
                                                          @Valid @RequestBody ComparisonProductRequest request) {
        return ResponseEntity.ok(comparisonService.addProduct(id, request));
    }

    @PutMapping("/{id}/products/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a compared product",
            description = "Updates the display order, highlight label, note, or (if changed) the underlying product "
                    + "for an existing entry.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compared product updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison, entry, or product not found"),
            @ApiResponse(responseCode = "409", description = "Product is already included in this comparison")
    })
    public ResponseEntity<ComparisonResponse> updateProduct(@Parameter(description = "Comparison id") @PathVariable UUID id,
                                                             @Parameter(description = "Compared product entry id") @PathVariable UUID itemId,
                                                             @Valid @RequestBody ComparisonProductRequest request) {
        return ResponseEntity.ok(comparisonService.updateProduct(id, itemId, request));
    }

    @DeleteMapping("/{id}/products/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Remove a compared product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Compared product removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison or entry not found")
    })
    public ResponseEntity<ComparisonResponse> removeProduct(@Parameter(description = "Comparison id") @PathVariable UUID id,
                                                             @Parameter(description = "Compared product entry id") @PathVariable UUID itemId) {
        return ResponseEntity.ok(comparisonService.removeProduct(id, itemId));
    }

    @PostMapping("/{id}/generate-table")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Automatically generate/refresh the comparison table",
            description = "Rebuilds the comparison's attribute rows from scratch out of each compared product's "
                    + "specifications and attributes (specs take precedence over an attribute of the same name). "
                    + "Safe to call repeatedly - always reflects the products' current data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison table generated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonResponse> generateComparisonTable(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.generateComparisonTable(id));
    }

    @PostMapping("/from-ai")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a comparison from a completed AI generation",
            description = "Consumes a COMPLETED AiGenerationRequest of content type COMPARISON into a new DRAFT "
                    + "comparison, using the generated content as the comparison body. Links the generation request "
                    + "back to the created comparison.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Comparison created from AI generation"),
            @ApiResponse(responseCode = "400", description = "Validation failed, generation has the wrong content type, or generation is not COMPLETED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Generation request, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<ComparisonResponse> createFromAiGeneration(@Valid @RequestBody ComparisonFromAiRequest request,
                                                                      @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(comparisonService.createFromAiGeneration(request, principal.getId()));
    }

    @PostMapping("/{id}/generate-pros-cons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate a pros & cons list for the compared products",
            description = "Sends the comparison's title, content, and compared product names to the configured AI "
                    + "provider to draft 3-5 pros and cons per product. Returns the tracked AiGenerationRequest; "
                    + "nothing is persisted onto the comparison automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pros & cons generation completed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison or AI provider not found")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateProsAndCons(
            @Parameter(description = "Comparison id") @PathVariable UUID id,
            @RequestBody(required = false) ComparisonProsConsGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(comparisonService.generateProsAndCons(id, request, principal.getId()));
    }

    @PostMapping("/{id}/generate-faq")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate FAQ content for a comparison",
            description = "Sends the comparison's title, excerpt, and content to the configured AI provider to "
                    + "draft a list of frequently asked questions with answers. Returns the tracked AiGenerationRequest.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "FAQ generation completed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison or AI provider not found")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateFaq(
            @Parameter(description = "Comparison id") @PathVariable UUID id,
            @RequestBody(required = false) ComparisonFaqGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(comparisonService.generateFaq(id, request, principal.getId()));
    }

    @GetMapping("/{id}/winner")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get the winner recommendation",
            description = "Algorithmically determines the winning compared product (highest rating; ties broken by "
                    + "lowest effective price, then display order) and returns a plain-language justification "
                    + "composed from the actual rating/price data. Not AI-generated. reason explains why no winner "
                    + "could be determined when no compared product has a rating.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Winner recommendation returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<ComparisonWinnerResponse> getWinnerRecommendation(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.getWinnerRecommendation(id));
    }

    @GetMapping("/{id}/schema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get Schema.org product comparison JSON-LD markup",
            description = "Deterministically built as a schema.org ItemList of the compared products (each with a "
                    + "Product/Offer entry) - not AI-generated.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Schema markup returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<SchemaOrgComparisonResponse> generateProductComparisonSchema(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        return ResponseEntity.ok(comparisonService.generateProductComparisonSchema(id));
    }

    @GetMapping("/{id}/related")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get related comparisons",
            description = "Algorithmically scored: same category is worth 2 points, each shared tag is worth 1 "
                    + "point. Only PUBLISHED comparisons are considered, ranked by score then recency.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related comparisons returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<List<ComparisonResponse>> getRelatedComparisons(
            @Parameter(description = "Comparison id") @PathVariable UUID id,
            @Parameter(description = "Maximum number of related comparisons to return") @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(comparisonService.getRelatedComparisons(id, limit));
    }

    @GetMapping("/popular")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get popular comparisons", description = "PUBLISHED comparisons ordered by view count, descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Popular comparisons returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ComparisonResponse>> getPopularComparisons(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(comparisonService.getPopularComparisons(pageable));
    }

    @GetMapping("/featured")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get featured comparisons", description = "PUBLISHED comparisons flagged as featured, ordered by publish date, descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Featured comparisons returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ComparisonResponse>> getFeaturedComparisons(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(comparisonService.getFeaturedComparisons(pageable));
    }

    @PostMapping("/{id}/view")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Record a view", description = "Increments the comparison's view count. Called explicitly by the consuming client once content is actually displayed.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "View recorded"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Comparison not found")
    })
    public ResponseEntity<Void> recordView(@Parameter(description = "Comparison id") @PathVariable UUID id) {
        comparisonService.recordView(id);
        return ResponseEntity.noContent().build();
    }

    // ===== FAQs =====

    @PostMapping("/{comparisonId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a comparison")
    public ResponseEntity<ComparisonFaqResponse> addFaq(
            @PathVariable UUID comparisonId, @Valid @RequestBody ComparisonFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comparisonFaqService.create(comparisonId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a comparison FAQ")
    public ResponseEntity<ComparisonFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody ComparisonFaqRequest request) {
        return ResponseEntity.ok(comparisonFaqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a comparison FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        comparisonFaqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{comparisonId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a comparison's FAQs")
    public ResponseEntity<List<ComparisonFaqResponse>> getFaqs(@PathVariable UUID comparisonId) {
        return ResponseEntity.ok(comparisonFaqService.getByComparison(comparisonId));
    }

    // ===== Sections =====

    @PostMapping("/{comparisonId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a section to a comparison", description = "Appends a titled content block (e.g. \"Introduction\", \"Quick Verdict\", \"Key Differences\").")
    public ResponseEntity<ComparisonSectionResponse> addSection(
            @PathVariable UUID comparisonId, @Valid @RequestBody ComparisonSectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comparisonSectionService.create(comparisonId, request));
    }

    @PutMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a comparison section")
    public ResponseEntity<ComparisonSectionResponse> updateSection(
            @PathVariable UUID id, @Valid @RequestBody ComparisonSectionRequest request) {
        return ResponseEntity.ok(comparisonSectionService.update(id, request));
    }

    @DeleteMapping("/sections/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a comparison section")
    public ResponseEntity<Void> deleteSection(@PathVariable UUID id) {
        comparisonSectionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{comparisonId}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a comparison's sections")
    public ResponseEntity<List<ComparisonSectionResponse>> getSections(@PathVariable UUID comparisonId) {
        return ResponseEntity.ok(comparisonSectionService.getByComparison(comparisonId));
    }
}
