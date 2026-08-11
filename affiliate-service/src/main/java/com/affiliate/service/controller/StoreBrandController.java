package com.affiliate.service.controller;

import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreBrandDetailResponse;
import com.affiliate.service.dto.response.StoreBrandSummary;
import com.affiliate.service.dto.response.StoreContentSummary;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.BrandService;
import com.affiliate.service.service.StoreBrandDetailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Unauthenticated storefront brand list + brand page. Every per-brand
 * endpoint is forced to active=true (see StoreBrandDetailServiceImpl),
 * same rule as the rest of /store/**.
 */
@RestController
@RequestMapping("/store/brands")
@RequiredArgsConstructor
@Tag(name = "Storefront Brands", description = "Anonymous, active-only brand list and brand page for affiliate-store")
public class StoreBrandController {

    private final BrandService brandService;
    private final ProductRepository productRepository;
    private final StoreBrandDetailService brandDetailService;

    @GetMapping
    @Operation(summary = "List storefront brands",
            description = "Flat list of active brands with live product counts, ordered by display order.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Brands returned")})
    public ResponseEntity<List<StoreBrandSummary>> list() {
        List<StoreBrandSummary> brands = brandService.getAll().stream()
                .filter(BrandResponse::active)
                .map(this::toSummary)
                .toList();
        return ResponseEntity.ok(brands);
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full brand page details",
            description = "Brand info/stats, category breakdown, curated product rails (featured/latest/best-selling/"
                    + "top-rated), pros/cons, expert review, and related brands in one call. Products/reviews/buying "
                    + "guides/comparisons/blogs are separate endpoints below.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Brand details returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<StoreBrandDetailResponse> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(brandDetailService.getDetail(slug));
    }

    @GetMapping("/{slug}/products")
    @Operation(summary = "List a brand's products",
            description = "Paginated, searchable, sortable product grid for the brand page.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @PathVariable String slug,
            @Parameter(description = "Free-text keyword matched against name/description/SKU") @RequestParam(required = false) String search,
            @Parameter(description = "Named sort key, e.g. price-asc, newest, rating") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(brandDetailService.getProducts(slug, search, sort, page, size));
    }

    @GetMapping("/{slug}/reviews")
    @Operation(summary = "List a brand's customer reviews", description = "Paginated, active reviews only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reviews returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<Page<BrandReviewResponse>> getReviews(
            @PathVariable String slug, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(brandDetailService.getReviews(slug, pageable));
    }

    @GetMapping("/{slug}/faqs")
    @Operation(summary = "List a brand's FAQs")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "FAQs returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<List<BrandFaqResponse>> getFaqs(@PathVariable String slug) {
        return ResponseEntity.ok(brandDetailService.getFaqs(slug));
    }

    @GetMapping("/{slug}/buying-guides")
    @Operation(summary = "List published buying guides that feature this brand's products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Buying guides returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<List<StoreContentSummary>> getBuyingGuides(@PathVariable String slug) {
        return ResponseEntity.ok(brandDetailService.getBuyingGuides(slug));
    }

    @GetMapping("/{slug}/comparisons")
    @Operation(summary = "List published comparisons that feature this brand's products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comparisons returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<List<StoreContentSummary>> getComparisons(@PathVariable String slug) {
        return ResponseEntity.ok(brandDetailService.getComparisons(slug));
    }

    @GetMapping("/{slug}/blogs")
    @Operation(summary = "List blogs related to this brand",
            description = "Category-overlap proxy - blogs whose category matches one of this brand's product categories "
                    + "(BlogArticle has no direct brand/product relation).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Blogs returned"),
            @ApiResponse(responseCode = "404", description = "Brand not found or not active")
    })
    public ResponseEntity<List<StoreContentSummary>> getBlogs(@PathVariable String slug) {
        return ResponseEntity.ok(brandDetailService.getBlogs(slug));
    }

    private StoreBrandSummary toSummary(BrandResponse brand) {
        long productCount = productRepository.countByBrandIdAndActiveTrueAndPublishedTrue(brand.id());
        return new StoreBrandSummary(brand.id(), brand.name(), brand.slug(), brand.logoUrl(), productCount);
    }
}
