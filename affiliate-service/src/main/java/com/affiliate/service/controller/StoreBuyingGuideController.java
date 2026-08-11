package com.affiliate.service.controller;

import com.affiliate.service.dto.response.BuyingGuideProductView;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.StoreBuyingGuideDetailResponse;
import com.affiliate.service.dto.response.StoreBuyingGuideSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.StoreBuyingGuideService;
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
 * Unauthenticated storefront buying-guide listing/detail. Every per-guide
 * endpoint is forced to PUBLISHED status (see StoreBuyingGuideServiceImpl),
 * same rule as the rest of /store/**.
 */
@RestController
@RequestMapping("/store/buying-guides")
@RequiredArgsConstructor
@Tag(name = "Storefront Buying Guides", description = "Anonymous, published-only buying guide listing and detail for affiliate-store")
public class StoreBuyingGuideController {

    private static final int DEFAULT_RELATED_LIMIT = 5;
    private static final int DEFAULT_CONTENT_LIMIT = 4;

    private final StoreBuyingGuideService buyingGuideService;
    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "List storefront buying guides", description = "Paginated, searchable, filterable, sortable listing.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Guides returned")})
    public ResponseEntity<Page<StoreBuyingGuideSummary>> list(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content") @RequestParam(required = false) String search,
            @Parameter(description = "Category slug") @RequestParam(required = false) String category,
            @Parameter(description = "newest, popularity, rating, az, za") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UUID categoryId = resolveCategoryId(category);
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? size : 20;

        return ResponseEntity.ok(buyingGuideService.search(search, categoryId, sort, resolvedPage, resolvedSize));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full buying guide details",
            description = "Guide content, sections, recommended products (with pricing/rating/pros-cons), FAQs, "
                    + "expert review, and related products/categories in one call. Related buying guides/"
                    + "comparisons/blogs are separate endpoints below.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guide details returned"),
            @ApiResponse(responseCode = "404", description = "Guide not found or not published")
    })
    public ResponseEntity<StoreBuyingGuideDetailResponse> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(buyingGuideService.getDetail(slug));
    }

    @GetMapping("/{slug}/products")
    @Operation(summary = "List a guide's recommended products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Guide not found or not published")
    })
    public ResponseEntity<List<BuyingGuideProductView>> getProducts(@PathVariable String slug) {
        return ResponseEntity.ok(buyingGuideService.getProducts(slug));
    }

    @GetMapping("/{slug}/related")
    @Operation(summary = "List related buying guides", description = "Same category as this guide, published only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related guides returned"),
            @ApiResponse(responseCode = "404", description = "Guide not found or not published")
    })
    public ResponseEntity<List<StoreBuyingGuideSummary>> getRelated(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(buyingGuideService.getRelated(slug, limit != null ? limit : DEFAULT_RELATED_LIMIT));
    }

    @GetMapping("/{slug}/comparisons")
    @Operation(summary = "List published comparisons that feature this guide's recommended products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparisons returned"),
            @ApiResponse(responseCode = "404", description = "Guide not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getComparisons(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(buyingGuideService.getComparisons(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
    }

    @GetMapping("/{slug}/blogs")
    @Operation(summary = "List blogs related to this guide", description = "Category-overlap proxy - blogs in this guide's own category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Blogs returned"),
            @ApiResponse(responseCode = "404", description = "Guide not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getBlogs(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(buyingGuideService.getBlogs(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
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
}
