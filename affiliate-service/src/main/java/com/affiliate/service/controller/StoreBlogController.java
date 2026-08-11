package com.affiliate.service.controller;

import com.affiliate.service.dto.response.BlogCategorySummary;
import com.affiliate.service.dto.response.BlogTagSummary;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBlogCategoryResponse;
import com.affiliate.service.dto.response.StoreBlogDetailResponse;
import com.affiliate.service.dto.response.StoreBlogSummary;
import com.affiliate.service.dto.response.StoreBlogTagResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.exception.TagNotFoundException;
import com.affiliate.service.repository.TagRepository;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.StoreBlogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Unauthenticated storefront blog listing/detail. Every per-article
 * endpoint is forced to PUBLISHED status (see StoreBlogServiceImpl), same
 * rule as the rest of /store/**.
 */
@RestController
@RequestMapping("/store/blogs")
@RequiredArgsConstructor
@Tag(name = "Storefront Blogs", description = "Anonymous, published-only blog listing and detail for affiliate-store")
public class StoreBlogController {

    private static final int DEFAULT_RELATED_LIMIT = 5;
    private static final int DEFAULT_CONTENT_LIMIT = 4;

    private final StoreBlogService blogService;
    private final CategoryService categoryService;
    private final TagRepository tagRepository;

    @GetMapping("/categories")
    @Operation(summary = "List blog categories with article counts", description = "Categories used by at least one published article - for the listing page's category widget.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Categories returned")})
    public ResponseEntity<List<BlogCategorySummary>> getBlogCategories() {
        return ResponseEntity.ok(blogService.getBlogCategories());
    }

    @GetMapping("/tags")
    @Operation(summary = "List blog tags with article counts", description = "Tags used by at least one published article - for the listing page's tag widget.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Tags returned")})
    public ResponseEntity<List<BlogTagSummary>> getBlogTags() {
        return ResponseEntity.ok(blogService.getBlogTags());
    }

    @GetMapping
    @Operation(summary = "List storefront blog articles", description = "Paginated, searchable, filterable, sortable listing.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Articles returned")})
    public ResponseEntity<Page<StoreBlogSummary>> list(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content") @RequestParam(required = false) String search,
            @Parameter(description = "Category slug") @RequestParam(required = false) String category,
            @Parameter(description = "Tag slug") @RequestParam(required = false) String tag,
            @Parameter(description = "latest, oldest, popular, mostViewed, az, za") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UUID categoryId = resolveCategoryId(category);
        UUID tagId = resolveTagId(tag);
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? size : 20;

        return ResponseEntity.ok(blogService.search(search, categoryId, tagId, sort, resolvedPage, resolvedSize));
    }

    @GetMapping("/category/{slug}")
    @Operation(summary = "Get a blog category page", description = "Category metadata, blog count, paginated blogs in that category, and related categories.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category page returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<StoreBlogCategoryResponse> getByCategory(
            @PathVariable String slug,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? size : 20;
        return ResponseEntity.ok(blogService.getByCategory(slug, resolvedPage, resolvedSize));
    }

    @GetMapping("/tag/{slug}")
    @Operation(summary = "Get a blog tag page", description = "Tag metadata, blog count, paginated blogs with that tag, and related tags.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tag page returned"),
            @ApiResponse(responseCode = "404", description = "Tag not found")
    })
    public ResponseEntity<StoreBlogTagResponse> getByTag(
            @PathVariable String slug,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? size : 20;
        return ResponseEntity.ok(blogService.getByTag(slug, resolvedPage, resolvedSize));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full blog article details",
            description = "Article content, tags, FAQs, and related products/categories in one call. Related "
                    + "blogs/buying-guides/comparisons are separate endpoints below.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Article details returned"),
            @ApiResponse(responseCode = "404", description = "Article not found or not published")
    })
    public ResponseEntity<StoreBlogDetailResponse> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(blogService.getDetail(slug));
    }

    @GetMapping("/{slug}/related")
    @Operation(summary = "List related blog articles", description = "Same category as this article, published only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related articles returned"),
            @ApiResponse(responseCode = "404", description = "Article not found or not published")
    })
    public ResponseEntity<List<StoreBlogSummary>> getRelated(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(blogService.getRelated(slug, limit != null ? limit : DEFAULT_RELATED_LIMIT));
    }

    @GetMapping("/{slug}/products")
    @Operation(summary = "List products related to this article", description = "Derived from the article's own category (blogs have no direct product relation).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Article not found or not published")
    })
    public ResponseEntity<List<ProductResponse>> getProducts(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(blogService.getProducts(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
    }

    @GetMapping("/{slug}/buying-guides")
    @Operation(summary = "List published buying guides related to this article", description = "Category-overlap proxy - guides in this article's own category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buying guides returned"),
            @ApiResponse(responseCode = "404", description = "Article not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getBuyingGuides(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(blogService.getBuyingGuides(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
    }

    @GetMapping("/{slug}/comparisons")
    @Operation(summary = "List published comparisons related to this article", description = "Category-overlap proxy - comparisons in this article's own category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparisons returned"),
            @ApiResponse(responseCode = "404", description = "Article not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getComparisons(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(blogService.getComparisons(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
    }

    private UUID resolveCategoryId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        CategoryResponse category = categoryService.getBySlug(slug);
        if (!category.active()) {
            throw new CategoryNotFoundException(slug);
        }
        return category.id();
    }

    private UUID resolveTagId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        com.affiliate.service.entity.Tag tag = tagRepository.findBySlug(slug).orElseThrow(() -> new TagNotFoundException(slug));
        return tag.getId();
    }
}
