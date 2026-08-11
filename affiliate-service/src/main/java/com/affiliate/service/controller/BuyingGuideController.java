package com.affiliate.service.controller;

import com.affiliate.service.dto.request.BuyingGuideExpertReviewRequest;
import com.affiliate.service.dto.request.BuyingGuideFaqGenerationRequest;
import com.affiliate.service.dto.request.BuyingGuideFaqRequest;
import com.affiliate.service.dto.request.BuyingGuideFromAiRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRankingRequest;
import com.affiliate.service.dto.request.BuyingGuideProductRequest;
import com.affiliate.service.dto.request.BuyingGuideRequest;
import com.affiliate.service.dto.request.BuyingGuideSchedulePublicationRequest;
import com.affiliate.service.dto.request.BuyingGuideSearchRequest;
import com.affiliate.service.dto.request.BuyingGuideSectionRequest;
import com.affiliate.service.dto.request.BuyingGuideSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BuyingGuideExpertReviewResponse;
import com.affiliate.service.dto.response.BuyingGuideFaqResponse;
import com.affiliate.service.dto.response.BuyingGuideResponse;
import com.affiliate.service.dto.response.SchemaOrgArticleResponse;
import com.affiliate.service.entity.BuyingGuideStatus;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.BuyingGuideExpertReviewService;
import com.affiliate.service.service.BuyingGuideFaqService;
import com.affiliate.service.service.BuyingGuideService;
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
@RequestMapping("/buying-guides")
@RequiredArgsConstructor
@Tag(name = "Buying Guides", description = "Buying guide authoring workflow (draft, review, publish, schedule), "
        + "recommended-product management, sections, AI integration, and discovery (related/popular/featured)")
public class BuyingGuideController {

    private final BuyingGuideService buyingGuideService;
    private final BuyingGuideFaqService buyingGuideFaqService;
    private final BuyingGuideExpertReviewService buyingGuideExpertReviewService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a buying guide",
            description = "Creates a new guide in DRAFT status. If slug is omitted, it is generated from the "
                    + "title and made unique automatically. The author is taken from the authenticated caller. "
                    + "Recommended products are added separately via POST /buying-guides/{id}/products.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Buying guide created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Referenced category or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BuyingGuideResponse> create(@Valid @RequestBody BuyingGuideRequest request,
                                                       @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buyingGuideService.create(request, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a buying guide",
            description = "Replaces a guide's content fields. Workflow status and recommended products are never "
                    + "affected - use the dedicated draft/submit-for-review/publish/schedule and /products endpoints for those.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buying guide updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BuyingGuideResponse> update(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                       @Valid @RequestBody BuyingGuideRequest request) {
        return ResponseEntity.ok(buyingGuideService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a buying guide", description = "Also deletes its recommended-product entries and sections.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Buying guide deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        buyingGuideService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a buying guide by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> getById(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        return ResponseEntity.ok(buyingGuideService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a buying guide by slug")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> getBySlug(@Parameter(description = "Buying guide slug") @PathVariable String slug) {
        return ResponseEntity.ok(buyingGuideService.getBySlug(slug));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Search/list buying guides",
            description = "Paginated, filterable listing. All filters are optional and combine; keyword matches "
                    + "title/excerpt/content.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guides returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BuyingGuideResponse>> search(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by category id") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by tag id") @RequestParam(required = false) UUID tagId,
            @Parameter(description = "Filter by author id") @RequestParam(required = false) UUID authorId,
            @Parameter(description = "Filter by workflow status") @RequestParam(required = false) BuyingGuideStatus status,
            @Parameter(description = "Filter by featured state") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Filter by AI-generated state") @RequestParam(required = false) Boolean aiGenerated,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        BuyingGuideSearchRequest criteria =
                new BuyingGuideSearchRequest(keyword, categoryId, tagId, authorId, status, featured, aiGenerated);
        return ResponseEntity.ok(buyingGuideService.search(criteria, pageable));
    }

    @PutMapping("/{id}/draft")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Save a guide as a draft",
            description = "Updates content and forces status back to DRAFT, regardless of the guide's current "
                    + "status (e.g. pulling an in-review or scheduled guide back for further edits).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Draft saved"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BuyingGuideResponse> saveDraft(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                          @Valid @RequestBody BuyingGuideRequest request) {
        return ResponseEntity.ok(buyingGuideService.saveDraft(id, request));
    }

    @PatchMapping("/{id}/submit-for-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Submit a guide for review", description = "Only valid from DRAFT status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide submitted for review"),
            @ApiResponse(responseCode = "400", description = "Guide is not currently in DRAFT status"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> submitForReview(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        return ResponseEntity.ok(buyingGuideService.submitForReview(id));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Publish a guide",
            description = "Valid from DRAFT, IN_REVIEW, or SCHEDULED. Stamps publishedAt and clears any pending schedule.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide published"),
            @ApiResponse(responseCode = "400", description = "Guide is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> publish(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        return ResponseEntity.ok(buyingGuideService.publish(id));
    }

    @PatchMapping("/{id}/schedule")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Schedule a guide for future publication",
            description = "Sets status to SCHEDULED with the given future publish time. A background task publishes "
                    + "it automatically once due. Not valid once the guide is already PUBLISHED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide scheduled"),
            @ApiResponse(responseCode = "400", description = "Validation failed (scheduledPublishAt must be in the future), or guide is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> schedulePublication(
            @Parameter(description = "Buying guide id") @PathVariable UUID id,
            @Valid @RequestBody BuyingGuideSchedulePublicationRequest request) {
        return ResponseEntity.ok(buyingGuideService.schedulePublication(id, request));
    }

    @PostMapping("/{id}/products")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a recommended product",
            description = "Adds a product recommendation with an optional display order, label (e.g. \"Best "
                    + "Overall\"), and note. A product cannot be recommended twice in the same guide.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product added"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or product not found"),
            @ApiResponse(responseCode = "409", description = "Product is already recommended in this guide")
    })
    public ResponseEntity<BuyingGuideResponse> addProduct(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                           @Valid @RequestBody BuyingGuideProductRequest request) {
        return ResponseEntity.ok(buyingGuideService.addProduct(id, request));
    }

    @PutMapping("/{id}/products/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a recommended product",
            description = "Updates the display order, label, note, or (if changed) the underlying product for an "
                    + "existing recommendation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product recommendation updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide, recommendation, or product not found"),
            @ApiResponse(responseCode = "409", description = "Product is already recommended in this guide")
    })
    public ResponseEntity<BuyingGuideResponse> updateProduct(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                              @Parameter(description = "Recommendation id") @PathVariable UUID itemId,
                                                              @Valid @RequestBody BuyingGuideProductRequest request) {
        return ResponseEntity.ok(buyingGuideService.updateProduct(id, itemId, request));
    }

    @DeleteMapping("/{id}/products/{itemId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Remove a recommended product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product recommendation removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or recommendation not found")
    })
    public ResponseEntity<BuyingGuideResponse> removeProduct(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                              @Parameter(description = "Recommendation id") @PathVariable UUID itemId) {
        return ResponseEntity.ok(buyingGuideService.removeProduct(id, itemId));
    }

    @PutMapping("/{id}/products/order")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Reorder recommended products",
            description = "Bulk re-ranks recommended products. The request must contain exactly the guide's "
                    + "current recommendation ids, in the desired order, with no duplicates and none missing.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products reordered"),
            @ApiResponse(responseCode = "400", description = "The submitted id list is not an exact permutation of the guide's current recommendations"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> reorderProducts(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                                @Valid @RequestBody BuyingGuideProductRankingRequest request) {
        return ResponseEntity.ok(buyingGuideService.reorderProducts(id, request));
    }

    @PostMapping("/{id}/sections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a section", description = "Appends a titled content section to the guide (e.g. \"How We Tested\", \"What to Look For\").")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Section added"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<BuyingGuideResponse> addSection(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                           @Valid @RequestBody BuyingGuideSectionRequest request) {
        return ResponseEntity.ok(buyingGuideService.addSection(id, request));
    }

    @PutMapping("/{id}/sections/{sectionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Section updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or section not found")
    })
    public ResponseEntity<BuyingGuideResponse> updateSection(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                              @Parameter(description = "Section id") @PathVariable UUID sectionId,
                                                              @Valid @RequestBody BuyingGuideSectionRequest request) {
        return ResponseEntity.ok(buyingGuideService.updateSection(id, sectionId, request));
    }

    @DeleteMapping("/{id}/sections/{sectionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Remove a section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Section removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or section not found")
    })
    public ResponseEntity<BuyingGuideResponse> removeSection(@Parameter(description = "Buying guide id") @PathVariable UUID id,
                                                              @Parameter(description = "Section id") @PathVariable UUID sectionId) {
        return ResponseEntity.ok(buyingGuideService.removeSection(id, sectionId));
    }

    @PostMapping("/from-ai")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a buying guide from a completed AI generation",
            description = "Consumes a COMPLETED AiGenerationRequest of content type BUYING_GUIDE into a new DRAFT "
                    + "guide, using the generated content as the guide body. Links the generation request back to "
                    + "the created guide.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Buying guide created from AI generation"),
            @ApiResponse(responseCode = "400", description = "Validation failed, generation has the wrong content type, or generation is not COMPLETED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Generation request, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BuyingGuideResponse> createFromAiGeneration(@Valid @RequestBody BuyingGuideFromAiRequest request,
                                                                       @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(buyingGuideService.createFromAiGeneration(request, principal.getId()));
    }

    @PostMapping("/{id}/generate-seo")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate SEO metadata for a guide",
            description = "Sends the guide's title, excerpt, and content to the configured AI provider to draft "
                    + "a meta title and description. Returns the tracked AiGenerationRequest; nothing is persisted "
                    + "onto the guide automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "SEO metadata generation completed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or AI provider not found")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateSeoMetadata(
            @Parameter(description = "Buying guide id") @PathVariable UUID id,
            @RequestBody(required = false) BuyingGuideSeoGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(buyingGuideService.generateSeoMetadata(id, request, principal.getId()));
    }

    @PostMapping("/{id}/generate-faq")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate FAQ content for a guide",
            description = "Sends the guide's title, excerpt, and content to the configured AI provider to draft a "
                    + "list of frequently asked questions with answers. Returns the tracked AiGenerationRequest.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "FAQ generation completed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide or AI provider not found")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateFaq(
            @Parameter(description = "Buying guide id") @PathVariable UUID id,
            @RequestBody(required = false) BuyingGuideFaqGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(buyingGuideService.generateFaq(id, request, principal.getId()));
    }

    @GetMapping("/{id}/schema")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get Schema.org Article JSON-LD markup for a guide",
            description = "Deterministically built from the guide's existing fields (title, excerpt/content, "
                    + "image, author, publish/update timestamps) - not AI-generated.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Schema markup returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<SchemaOrgArticleResponse> generateArticleSchema(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        return ResponseEntity.ok(buyingGuideService.generateArticleSchema(id));
    }

    @GetMapping("/{id}/related")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get related buying guides",
            description = "Algorithmically scored: same category is worth 2 points, each shared tag is worth 1 "
                    + "point. Only PUBLISHED guides are considered, ranked by score then recency.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related guides returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<List<BuyingGuideResponse>> getRelatedGuides(
            @Parameter(description = "Buying guide id") @PathVariable UUID id,
            @Parameter(description = "Maximum number of related guides to return") @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(buyingGuideService.getRelatedGuides(id, limit));
    }

    @GetMapping("/popular")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get popular buying guides", description = "PUBLISHED guides ordered by view count, descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Popular guides returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BuyingGuideResponse>> getPopularGuides(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(buyingGuideService.getPopularGuides(pageable));
    }

    @GetMapping("/featured")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get featured buying guides", description = "PUBLISHED guides flagged as featured, ordered by publish date, descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Featured guides returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BuyingGuideResponse>> getFeaturedGuides(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(buyingGuideService.getFeaturedGuides(pageable));
    }

    @PostMapping("/{id}/view")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER', 'USER')")
    @Operation(summary = "Record a view", description = "Increments the guide's view count. Called explicitly by the consuming client once content is actually displayed.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "View recorded"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Guide not found")
    })
    public ResponseEntity<Void> recordView(@Parameter(description = "Buying guide id") @PathVariable UUID id) {
        buyingGuideService.recordView(id);
        return ResponseEntity.noContent().build();
    }

    // ===== FAQs =====

    @PostMapping("/{guideId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a buying guide")
    public ResponseEntity<BuyingGuideFaqResponse> addFaq(
            @PathVariable UUID guideId, @Valid @RequestBody BuyingGuideFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(buyingGuideFaqService.create(guideId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a buying guide FAQ")
    public ResponseEntity<BuyingGuideFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody BuyingGuideFaqRequest request) {
        return ResponseEntity.ok(buyingGuideFaqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a buying guide FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        buyingGuideFaqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{guideId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a buying guide's FAQs")
    public ResponseEntity<List<BuyingGuideFaqResponse>> getFaqs(@PathVariable UUID guideId) {
        return ResponseEntity.ok(buyingGuideFaqService.getByGuide(guideId));
    }

    // ===== Expert Review =====

    @PutMapping("/{guideId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create or replace a buying guide's expert review")
    public ResponseEntity<BuyingGuideExpertReviewResponse> upsertExpertReview(
            @PathVariable UUID guideId, @Valid @RequestBody BuyingGuideExpertReviewRequest request) {
        return ResponseEntity.ok(buyingGuideExpertReviewService.upsert(guideId, request));
    }

    @DeleteMapping("/{guideId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a buying guide's expert review")
    public ResponseEntity<Void> deleteExpertReview(@PathVariable UUID guideId) {
        buyingGuideExpertReviewService.delete(guideId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{guideId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a buying guide's expert review")
    public ResponseEntity<BuyingGuideExpertReviewResponse> getExpertReview(@PathVariable UUID guideId) {
        return buyingGuideExpertReviewService.getByGuide(guideId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
