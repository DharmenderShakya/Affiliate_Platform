package com.affiliate.service.controller;

import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.dto.response.StoreProductDetailResponse;
import com.affiliate.service.exception.BrandNotFoundException;
import com.affiliate.service.exception.CategoryNotFoundException;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.CategoryService;
import com.affiliate.service.service.ProductService;
import com.affiliate.service.service.StoreProductDetailService;
import com.affiliate.service.util.ProductSortResolver;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Unauthenticated storefront catalog browsing/search. Every response is
 * forced to active=true (unless the caller explicitly asks for
 * out-of-stock via `availability`) and published=true - see
 * StoreProductController#buildCriteria and StoreHomeServiceImpl for the
 * same rule applied elsewhere.
 */
@RestController
@RequestMapping("/store/products")
@RequiredArgsConstructor
@Tag(name = "Storefront Products", description = "Anonymous, filterable product listing/search for affiliate-store")
public class StoreProductController {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final ProductService productService;
    private final CategoryService categoryService;
    private final BrandService brandService;
    private final StoreProductDetailService productDetailService;

    @GetMapping
    @Operation(summary = "List storefront products", description = "Paginated, filterable catalog listing.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Products returned")})
    public ResponseEntity<Page<ProductResponse>> list(
            @Parameter(description = "Category slug") @RequestParam(required = false) String category,
            @Parameter(description = "Brand slug") @RequestParam(required = false) String brand,
            @Parameter(description = "Minimum price (inclusive)") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price (inclusive)") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Minimum star rating") @RequestParam(required = false) BigDecimal rating,
            @Parameter(description = "'in_stock' or 'out_of_stock'") @RequestParam(required = false) String availability,
            @Parameter(description = "Only products with an active discount") @RequestParam(required = false) Boolean discount,
            @Parameter(description = "Only featured products") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Only trending products") @RequestParam(required = false) Boolean trending,
            @Parameter(description = "Only best-seller products") @RequestParam(required = false) Boolean bestSeller,
            @Parameter(description = "Named sort key, e.g. price-asc, newest, rating") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UUID categoryId = resolveCategoryId(category);
        UUID brandId = resolveBrandId(brand);
        ProductSearchRequest criteria = buildCriteria(
                null, categoryId, brandId, minPrice, maxPrice, rating, availability, discount, featured, trending, bestSeller);

        return ResponseEntity.ok(productService.search(criteria, buildPageable(page, size, sort)));
    }

    @GetMapping("/search")
    @Operation(summary = "Search storefront products", description = "Free-text keyword search with the same filters as the listing endpoint.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Matching products returned")})
    public ResponseEntity<Page<ProductResponse>> search(
            @Parameter(description = "Free-text keyword matched against name/description/SKU") @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal rating,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) Boolean discount,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean bestSeller,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        UUID categoryId = resolveCategoryId(category);
        UUID brandId = resolveBrandId(brand);
        ProductSearchRequest criteria = buildCriteria(
                search, categoryId, brandId, minPrice, maxPrice, rating, availability, discount, featured, trending, bestSeller);

        return ResponseEntity.ok(productService.search(criteria, buildPageable(page, size, sort)));
    }

    @GetMapping("/category/{slug}")
    @Operation(summary = "List products in a category")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<Page<ProductResponse>> byCategory(
            @PathVariable String slug,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal rating,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) Boolean discount,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean bestSeller,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        CategoryResponse category = resolveActiveCategory(slug);
        UUID brandId = resolveBrandId(brand);
        ProductSearchRequest criteria = buildCriteria(
                null, category.id(), brandId, minPrice, maxPrice, rating, availability, discount, featured, trending, bestSeller);

        return ResponseEntity.ok(productService.search(criteria, buildPageable(page, size, sort)));
    }

    @GetMapping("/brand/{slug}")
    @Operation(summary = "List products from a brand")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<Page<ProductResponse>> byBrand(
            @PathVariable String slug,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) BigDecimal rating,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) Boolean discount,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean bestSeller,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        BrandResponse storeBrand = resolveActiveBrand(slug);
        UUID categoryId = resolveCategoryId(category);
        ProductSearchRequest criteria = buildCriteria(
                null, categoryId, storeBrand.id(), minPrice, maxPrice, rating, availability, discount, featured, trending, bestSeller);

        return ResponseEntity.ok(productService.search(criteria, buildPageable(page, size, sort)));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full product details",
            description = "Product summary, gallery, features, specifications, pros/cons, rating breakdown and "
                    + "expert review in one call. Reviews/FAQs/related items/buying guides/comparisons are "
                    + "separate endpoints below.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product details returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<StoreProductDetailResponse> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(productDetailService.getDetail(slug));
    }

    @GetMapping("/{slug}/reviews")
    @Operation(summary = "List a product's customer reviews", description = "Paginated, active reviews only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reviews returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<Page<ProductReviewResponse>> getReviews(
            @PathVariable String slug, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(productDetailService.getReviews(slug, pageable));
    }

    @GetMapping("/{slug}/faqs")
    @Operation(summary = "List a product's FAQs")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "FAQs returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<List<ProductFaqResponse>> getFaqs(@PathVariable String slug) {
        return ResponseEntity.ok(productDetailService.getFaqs(slug));
    }

    @GetMapping("/{slug}/related")
    @Operation(summary = "List a product's related products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Related products returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<List<ProductResponse>> getRelated(@PathVariable String slug) {
        return ResponseEntity.ok(productDetailService.getRelatedProducts(slug));
    }

    @GetMapping("/{slug}/buying-guides")
    @Operation(summary = "List published buying guides that feature this product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buying guides returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<List<StoreContentSummary>> getBuyingGuides(@PathVariable String slug) {
        return ResponseEntity.ok(productDetailService.getBuyingGuides(slug));
    }

    @GetMapping("/{slug}/comparisons")
    @Operation(summary = "List published comparisons that feature this product")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparisons returned"),
            @ApiResponse(responseCode = "404", description = "Product not found, not published, or not active")
    })
    public ResponseEntity<List<StoreContentSummary>> getComparisons(@PathVariable String slug) {
        return ResponseEntity.ok(productDetailService.getComparisons(slug));
    }

    private ProductSearchRequest buildCriteria(
            String keyword, UUID categoryId, UUID brandId, BigDecimal minPrice, BigDecimal maxPrice,
            BigDecimal minRating, String availability, Boolean discount, Boolean featured, Boolean trending,
            Boolean bestSeller) {
        Boolean active = resolveAvailability(availability);
        return new ProductSearchRequest(
                keyword, categoryId, brandId, active, featured, true, minPrice, maxPrice, minRating, discount, bestSeller, trending);
    }

    // Defaults to "in stock" (active=true) when no explicit availability is
    // requested - see the class-level Javadoc for why "out_of_stock" is
    // allowed through at all despite the public API normally hiding inactive
    // products: it's an intentional, honest filter (an affiliate catalog
    // only ever lists available items, so this legitimately returns empty).
    private Boolean resolveAvailability(String availability) {
        if (availability == null || availability.isBlank()) {
            return true;
        }
        return switch (availability.trim().toLowerCase()) {
            case "out_of_stock" -> false;
            default -> true;
        };
    }

    private UUID resolveCategoryId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return resolveActiveCategory(slug).id();
    }

    private UUID resolveBrandId(String slug) {
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return resolveActiveBrand(slug).id();
    }

    private CategoryResponse resolveActiveCategory(String slug) {
        CategoryResponse category = categoryService.getBySlug(slug);
        if (!category.active()) {
            throw new CategoryNotFoundException(slug);
        }
        return category;
    }

    private BrandResponse resolveActiveBrand(String slug) {
        BrandResponse brandResponse = brandService.getBySlug(slug);
        if (!brandResponse.active()) {
            throw new BrandNotFoundException(slug);
        }
        return brandResponse;
    }

    private Pageable buildPageable(Integer page, Integer size, String sort) {
        int resolvedPage = page != null && page >= 0 ? page : 0;
        int resolvedSize = size != null && size > 0 ? Math.min(size, 100) : DEFAULT_PAGE_SIZE;
        Sort resolvedSort = ProductSortResolver.resolve(sort);
        return PageRequest.of(resolvedPage, resolvedSize, resolvedSort);
    }
}
