package com.affiliate.service.controller;

import com.affiliate.service.dto.request.BlogArticleFromAiRequest;
import com.affiliate.service.dto.request.BlogArticleRequest;
import com.affiliate.service.dto.request.BlogArticleSearchRequest;
import com.affiliate.service.dto.request.BlogFaqRequest;
import com.affiliate.service.dto.request.BlogSchedulePublicationRequest;
import com.affiliate.service.dto.request.BlogSeoGenerationRequest;
import com.affiliate.service.dto.response.AiGenerationRequestResponse;
import com.affiliate.service.dto.response.BlogArticleResponse;
import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogFaqResponse;
import com.affiliate.service.dto.response.BlogTagSummary;
import com.affiliate.service.entity.BlogArticleStatus;
import com.affiliate.service.security.UserPrincipal;
import com.affiliate.service.service.BlogFaqService;
import com.affiliate.service.service.BlogService;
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
@RequestMapping("/blog-articles")
@RequiredArgsConstructor
@Tag(name = "Blog", description = "Blog article authoring workflow: draft, review, publish, and schedule")
public class BlogArticleController {

    private final BlogService blogService;
    private final BlogFaqService blogFaqService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a blog article",
            description = "Creates a new article in DRAFT status. If slug is omitted, it is generated from the "
                    + "title and made unique automatically. The author is taken from the authenticated caller.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Article created"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Referenced category or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BlogArticleResponse> create(@Valid @RequestBody BlogArticleRequest request,
                                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogService.create(request, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a blog article",
            description = "Replaces an article's content fields. Workflow status is never affected - use the "
                    + "dedicated draft/submit-for-review/publish/schedule endpoints for that.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BlogArticleResponse> update(@Parameter(description = "Article id") @PathVariable UUID id,
                                                        @Valid @RequestBody BlogArticleRequest request) {
        return ResponseEntity.ok(blogService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a blog article")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Article deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Article id") @PathVariable UUID id) {
        blogService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a blog article by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<BlogArticleResponse> getById(@Parameter(description = "Article id") @PathVariable UUID id) {
        return ResponseEntity.ok(blogService.getById(id));
    }

    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a blog article by slug")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<BlogArticleResponse> getBySlug(@Parameter(description = "Article slug") @PathVariable String slug) {
        return ResponseEntity.ok(blogService.getBySlug(slug));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Search/list blog articles",
            description = "Paginated, filterable listing. All filters are optional and combine; keyword matches "
                    + "title/excerpt/content.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Articles returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BlogArticleResponse>> search(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by category id") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by tag id") @RequestParam(required = false) UUID tagId,
            @Parameter(description = "Filter by author id") @RequestParam(required = false) UUID authorId,
            @Parameter(description = "Filter by workflow status") @RequestParam(required = false) BlogArticleStatus status,
            @Parameter(description = "Filter by featured state") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Filter by AI-generated state") @RequestParam(required = false) Boolean aiGenerated,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        BlogArticleSearchRequest criteria =
                new BlogArticleSearchRequest(keyword, categoryId, tagId, authorId, status, featured, aiGenerated);
        return ResponseEntity.ok(blogService.search(criteria, pageable));
    }

    @PutMapping("/{id}/draft")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Save an article as a draft",
            description = "Updates content and forces status back to DRAFT, regardless of the article's current "
                    + "status (e.g. pulling an in-review or scheduled article back for further edits).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Draft saved"),
            @ApiResponse(responseCode = "400", description = "Validation failed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BlogArticleResponse> saveDraft(@Parameter(description = "Article id") @PathVariable UUID id,
                                                           @Valid @RequestBody BlogArticleRequest request) {
        return ResponseEntity.ok(blogService.saveDraft(id, request));
    }

    @PatchMapping("/{id}/submit-for-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Submit an article for review", description = "Only valid from DRAFT status.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article submitted for review"),
            @ApiResponse(responseCode = "400", description = "Article is not currently in DRAFT status"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<BlogArticleResponse> submitForReview(@Parameter(description = "Article id") @PathVariable UUID id) {
        return ResponseEntity.ok(blogService.submitForReview(id));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Publish an article",
            description = "Valid from DRAFT, IN_REVIEW, or SCHEDULED. Stamps publishedAt and clears any pending schedule.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article published"),
            @ApiResponse(responseCode = "400", description = "Article is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<BlogArticleResponse> publish(@Parameter(description = "Article id") @PathVariable UUID id) {
        return ResponseEntity.ok(blogService.publish(id));
    }

    @PatchMapping("/{id}/schedule")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Schedule an article for future publication",
            description = "Sets status to SCHEDULED with the given future publish time. A background task publishes "
                    + "it automatically once due. Not valid once the article is already PUBLISHED.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article scheduled"),
            @ApiResponse(responseCode = "400", description = "Validation failed (scheduledPublishAt must be in the future), or article is already PUBLISHED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<BlogArticleResponse> schedulePublication(
            @Parameter(description = "Article id") @PathVariable UUID id,
            @Valid @RequestBody BlogSchedulePublicationRequest request) {
        return ResponseEntity.ok(blogService.schedulePublication(id, request));
    }

    @GetMapping("/categories")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List blog categories with article counts",
            description = "Categories used by at least one PUBLISHED article, with a count per category. This is "
                    + "a blog-specific usage view - full category CRUD lives under /categories.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Categories returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<BlogCategorySummary>> getBlogCategories() {
        return ResponseEntity.ok(blogService.getBlogCategories());
    }

    @GetMapping("/tags")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List blog tags with article counts",
            description = "Tags used by at least one PUBLISHED article, with a count per tag. This is a "
                    + "blog-specific usage view - full tag CRUD lives under /tags.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tags returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<BlogTagSummary>> getBlogTags() {
        return ResponseEntity.ok(blogService.getBlogTags());
    }

    @PostMapping("/{id}/tags/{tagId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Assign a tag to an article",
            description = "Adds a single tag without resending the full article body.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tag assigned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article or tag not found")
    })
    public ResponseEntity<BlogArticleResponse> assignTag(@Parameter(description = "Article id") @PathVariable UUID id,
                                                           @Parameter(description = "Tag id") @PathVariable UUID tagId) {
        return ResponseEntity.ok(blogService.assignTag(id, tagId));
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Remove a tag from an article")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tag removed"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article or tag not found")
    })
    public ResponseEntity<BlogArticleResponse> removeTag(@Parameter(description = "Article id") @PathVariable UUID id,
                                                           @Parameter(description = "Tag id") @PathVariable UUID tagId) {
        return ResponseEntity.ok(blogService.removeTag(id, tagId));
    }

    @GetMapping("/{id}/related")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get related articles",
            description = "Algorithmic recommendations: PUBLISHED articles ranked by shared category (+2) and "
                    + "shared tags (+1 each), most recent as tiebreaker. No manual curation required.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related articles returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<List<BlogArticleResponse>> getRelatedArticles(
            @Parameter(description = "Article id") @PathVariable UUID id,
            @Parameter(description = "Maximum number of results") @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(blogService.getRelatedArticles(id, limit));
    }

    @GetMapping("/popular")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List popular articles", description = "PUBLISHED articles ordered by view count, descending.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Popular articles returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BlogArticleResponse>> getPopularArticles(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(blogService.getPopularArticles(pageable));
    }

    @GetMapping("/featured")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List featured articles", description = "PUBLISHED and featured articles, most recently published first.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Featured articles returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<BlogArticleResponse>> getFeaturedArticles(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(blogService.getFeaturedArticles(pageable));
    }

    @PostMapping("/{id}/view")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Record a view",
            description = "Increments the article's view count by one. Not a side effect of GET requests - call "
                    + "this explicitly once content is actually consumed, so reads stay free of side effects.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "View recorded"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<Void> recordView(@Parameter(description = "Article id") @PathVariable UUID id) {
        blogService.recordView(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/generate-seo")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Generate SEO metadata for an article",
            description = "Uses the AI module (contentType=SEO_META) to suggest a meta title/description from the "
                    + "article's title/excerpt/content. Returns the generated text - it is not persisted on the "
                    + "article, since SEO fields are managed by the dedicated SEO module.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Generation request processed (see status field for outcome)"),
            @ApiResponse(responseCode = "400", description = "No aiProviderId given and no default AI provider is configured"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Article not found, or aiProviderId does not reference an existing AI provider")
    })
    public ResponseEntity<AiGenerationRequestResponse> generateSeoMetadata(
            @Parameter(description = "Article id") @PathVariable UUID id,
            @RequestBody(required = false) BlogSeoGenerationRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(blogService.generateSeoMetadata(id, request, principal.getId()));
    }

    @PostMapping("/from-ai")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a draft article from a completed AI generation",
            description = "Takes a COMPLETED generation request of contentType BLOG_ARTICLE (see POST "
                    + "/ai/generate-blog-article) and creates a new DRAFT article using its generated content as "
                    + "the body. The article is marked aiGenerated=true and still goes through the normal "
                    + "draft/review/publish workflow.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Article created"),
            @ApiResponse(responseCode = "400", description = "Generation is not of type BLOG_ARTICLE, or is not COMPLETED"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Generation request, category, or tag not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BlogArticleResponse> createFromAiGeneration(@Valid @RequestBody BlogArticleFromAiRequest request,
                                                                        @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(blogService.createFromAiGeneration(request, principal.getId()));
    }

    // ===== FAQs =====

    @PostMapping("/{articleId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a blog article")
    public ResponseEntity<BlogFaqResponse> addFaq(
            @PathVariable UUID articleId, @Valid @RequestBody BlogFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(blogFaqService.create(articleId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a blog article FAQ")
    public ResponseEntity<BlogFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody BlogFaqRequest request) {
        return ResponseEntity.ok(blogFaqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a blog article FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        blogFaqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{articleId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a blog article's FAQs")
    public ResponseEntity<List<BlogFaqResponse>> getFaqs(@PathVariable UUID articleId) {
        return ResponseEntity.ok(blogFaqService.getByArticle(articleId));
    }
}
