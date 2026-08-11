package com.affiliate.service.controller;

import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ComparisonProductView;
import com.affiliate.service.dto.response.StoreComparisonDetailResponse;
import com.affiliate.service.dto.response.StoreComparisonSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.StoreComparisonService;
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
 * Unauthenticated storefront comparison listing/detail. Every per-comparison
 * endpoint is forced to PUBLISHED status (see StoreComparisonServiceImpl),
 * same rule as the rest of /store/**.
 */
@RestController
@RequestMapping("/store/comparisons")
@RequiredArgsConstructor
@Tag(name = "Storefront Comparisons", description = "Anonymous, published-only product comparison listing and detail for affiliate-store")
public class StoreComparisonController {

    private static final int DEFAULT_RELATED_LIMIT = 5;
    private static final int DEFAULT_CONTENT_LIMIT = 4;

    private final StoreComparisonService comparisonService;
    private final CategoryService categoryService;
    private final BrandService brandService;

    @GetMapping
    @Operation(summary = "List storefront comparisons", description = "Paginated, searchable, filterable, sortable listing.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Comparisons returned")})
    public ResponseEntity<Page<StoreComparisonSummary>> list(
            @Parameter(description = "Free-text keyword matched against title/excerpt/content") @RequestParam(required = false) String search,
            @Parameter(description = "Category slug") @RequestParam(required = false) String category,
            @Parameter(description = "Brand slug - matches comparisons with at least one compared product from this brand")
            @RequestParam(required = false) String brand,
            @Parameter(description = "newest, popularity, rating, az, za") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UUID categoryId = resolveCategoryId(category);
        UUID brandId = resolveBrandId(brand);
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? size : 20;

        return ResponseEntity.ok(comparisonService.search(search, categoryId, brandId, sort, resolvedPage, resolvedSize));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full comparison details",
            description = "Comparison content, sections, compared products (with pricing/rating/scores/pros-cons), "
                    + "the dynamic comparison table (attributes), the algorithmic winner, FAQs, and related "
                    + "products/categories in one call. Related comparisons/buying-guides/blogs are separate "
                    + "endpoints below.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparison details returned"),
            @ApiResponse(responseCode = "404", description = "Comparison not found or not published")
    })
    public ResponseEntity<StoreComparisonDetailResponse> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(comparisonService.getDetail(slug));
    }

    @GetMapping("/{slug}/products")
    @Operation(summary = "List a comparison's compared products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Comparison not found or not published")
    })
    public ResponseEntity<List<ComparisonProductView>> getProducts(@PathVariable String slug) {
        return ResponseEntity.ok(comparisonService.getProducts(slug));
    }

    @GetMapping("/{slug}/related")
    @Operation(summary = "List related comparisons", description = "Same category as this comparison, published only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related comparisons returned"),
            @ApiResponse(responseCode = "404", description = "Comparison not found or not published")
    })
    public ResponseEntity<List<StoreComparisonSummary>> getRelated(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(comparisonService.getRelated(slug, limit != null ? limit : DEFAULT_RELATED_LIMIT));
    }

    @GetMapping("/{slug}/buying-guides")
    @Operation(summary = "List published buying guides that recommend this comparison's compared products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buying guides returned"),
            @ApiResponse(responseCode = "404", description = "Comparison not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getBuyingGuides(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(comparisonService.getBuyingGuides(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
    }

    @GetMapping("/{slug}/blogs")
    @Operation(summary = "List blogs related to this comparison", description = "Category-overlap proxy - blogs in this comparison's own category.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Blogs returned"),
            @ApiResponse(responseCode = "404", description = "Comparison not found or not published")
    })
    public ResponseEntity<List<StoreContentSummary>> getBlogs(
            @PathVariable String slug, @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(comparisonService.getBlogs(slug, limit != null ? limit : DEFAULT_CONTENT_LIMIT));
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

    private UUID resolveBrandId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        BrandResponse brand = brandService.getBySlug(slug);
        if (!brand.active()) {
            throw new BrandNotFoundException(slug);
        }
        return brand.id();
    }
}
