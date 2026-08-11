package com.affiliate.service.controller;

import com.affiliate.service.dto.request.ProductExpertReviewRequest;
import com.affiliate.service.dto.request.ProductFaqRequest;
import com.affiliate.service.dto.request.ProductProsConsRequest;
import com.affiliate.service.dto.request.ProductRatingBreakdownRequest;
import com.affiliate.service.dto.request.ProductRequest;
import com.affiliate.service.dto.request.ProductReviewRequest;
import com.affiliate.service.dto.request.ProductSearchRequest;
import com.affiliate.service.dto.response.ProductExpertReviewResponse;
import com.affiliate.service.dto.response.ProductFaqResponse;
import com.affiliate.service.dto.response.ProductProsConsResponse;
import com.affiliate.service.dto.response.ProductRatingBreakdownResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.ProductReviewResponse;
import com.affiliate.service.service.ProductExpertReviewService;
import com.affiliate.service.service.ProductFaqService;
import com.affiliate.service.service.ProductProsConsService;
import com.affiliate.service.service.ProductRatingBreakdownService;
import com.affiliate.service.service.ProductReviewService;
import com.affiliate.service.service.ProductService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Affiliate catalog: product listings that link out to a merchant via an affiliate URL")
public class ProductController {

    private final ProductService productService;
    private final ProductProsConsService prosConsService;
    private final ProductRatingBreakdownService ratingBreakdownService;
    private final ProductExpertReviewService expertReviewService;
    private final ProductFaqService faqService;
    private final ProductReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a product",
            description = "Creates a new product as a draft (unpublished). If slug is omitted, it is generated from "
                    + "the name and made unique automatically.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or discountPrice is not less than price"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Referenced category or brand not found"),
            @ApiResponse(responseCode = "409", description = "Slug or SKU already in use")
    })
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a product",
            description = "Replaces a product's details. Publish/active state is unaffected - use the dedicated "
                    + "publish/unpublish/activate/deactivate endpoints for those.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or discountPrice is not less than price"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product, category, or brand not found"),
            @ApiResponse(responseCode = "409", description = "Slug or SKU already in use")
    })
    public ResponseEntity<ProductResponse> update(@Parameter(description = "Product id") @PathVariable UUID id,
                                                    @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a product",
            description = "Soft-deletes a product - it is hidden from every read endpoint but not physically removed.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Product id") @PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List products",
            description = "Paginated, filterable listing (category/brand/active/featured/published/price range). "
                    + "For free-text search use GET /products/search instead.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ProductResponse>> getAll(
            @Parameter(description = "Filter by category id") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by brand id") @RequestParam(required = false) UUID brandId,
            @Parameter(description = "Filter by active state") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Filter by featured state") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Filter by published state") @RequestParam(required = false) Boolean published,
            @Parameter(description = "Minimum price (inclusive)") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price (inclusive)") @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20, sort = "displayOrder") Pageable pageable) {
        ProductSearchRequest criteria = new ProductSearchRequest(
                null, categoryId, brandId, active, featured, published, minPrice, maxPrice, null, null, null, null);
        return ResponseEntity.ok(productService.search(criteria, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a product by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> getById(@Parameter(description = "Product id") @PathVariable UUID id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    @GetMapping("/uuid/{uuid}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a product by UUID",
            description = "Equivalent to GET /products/{id} - a product's id is always a UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> getByUuid(@Parameter(description = "Product UUID") @PathVariable UUID uuid) {
        return ResponseEntity.ok(productService.getById(uuid));
    }

    @GetMapping("/slug/{slug}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a product by slug")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> getBySlug(@Parameter(description = "Product slug") @PathVariable String slug) {
        return ResponseEntity.ok(productService.getBySlug(slug));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Search products",
            description = "Paginated free-text search (matches name/description/SKU) combined with the same "
                    + "optional filters as GET /products.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Matching products returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ProductResponse>> search(
            @Parameter(description = "Free-text keyword matched against name/description/SKU")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "Filter by category id") @RequestParam(required = false) UUID categoryId,
            @Parameter(description = "Filter by brand id") @RequestParam(required = false) UUID brandId,
            @Parameter(description = "Filter by active state") @RequestParam(required = false) Boolean active,
            @Parameter(description = "Filter by featured state") @RequestParam(required = false) Boolean featured,
            @Parameter(description = "Filter by published state") @RequestParam(required = false) Boolean published,
            @Parameter(description = "Minimum price (inclusive)") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price (inclusive)") @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20, sort = "displayOrder") Pageable pageable) {
        ProductSearchRequest criteria = new ProductSearchRequest(
                keyword, categoryId, brandId, active, featured, published, minPrice, maxPrice, null, null, null, null);
        return ResponseEntity.ok(productService.search(criteria, pageable));
    }

    @GetMapping("/featured")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List featured products", description = "Paginated, ordered by display order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Featured products returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<Page<ProductResponse>> getFeatured(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(productService.getFeaturedProducts(pageable));
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Publish a product", description = "Marks a product as published (live).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product published"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> publish(@Parameter(description = "Product id") @PathVariable UUID id) {
        return ResponseEntity.ok(productService.publish(id));
    }

    @PatchMapping("/{id}/unpublish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Unpublish a product", description = "Reverts a product to draft (unpublished).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product unpublished"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> unpublish(@Parameter(description = "Product id") @PathVariable UUID id) {
        return ResponseEntity.ok(productService.unpublish(id));
    }

    @PatchMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Activate a product", description = "Marks a product as active (enabled).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product activated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> activate(@Parameter(description = "Product id") @PathVariable UUID id) {
        return ResponseEntity.ok(productService.activate(id));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Deactivate a product", description = "Marks a product as inactive (disabled).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product deactivated"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ResponseEntity<ProductResponse> deactivate(@Parameter(description = "Product id") @PathVariable UUID id) {
        return ResponseEntity.ok(productService.deactivate(id));
    }

    // ===== Pros & Cons =====

    @PostMapping("/{productId}/pros-cons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a pros/cons entry to a product")
    public ResponseEntity<ProductProsConsResponse> addProsCons(
            @PathVariable UUID productId, @Valid @RequestBody ProductProsConsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prosConsService.create(productId, request));
    }

    @PutMapping("/pros-cons/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a pros/cons entry")
    public ResponseEntity<ProductProsConsResponse> updateProsCons(
            @PathVariable UUID id, @Valid @RequestBody ProductProsConsRequest request) {
        return ResponseEntity.ok(prosConsService.update(id, request));
    }

    @DeleteMapping("/pros-cons/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a pros/cons entry")
    public ResponseEntity<Void> deleteProsCons(@PathVariable UUID id) {
        prosConsService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/pros-cons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a product's pros/cons entries")
    public ResponseEntity<List<ProductProsConsResponse>> getProsCons(@PathVariable UUID productId) {
        return ResponseEntity.ok(prosConsService.getByProduct(productId));
    }

    // ===== Rating Breakdown =====

    @PostMapping("/{productId}/rating-breakdown")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a rating breakdown entry to a product")
    public ResponseEntity<ProductRatingBreakdownResponse> addRatingBreakdown(
            @PathVariable UUID productId, @Valid @RequestBody ProductRatingBreakdownRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ratingBreakdownService.create(productId, request));
    }

    @PutMapping("/rating-breakdown/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a rating breakdown entry")
    public ResponseEntity<ProductRatingBreakdownResponse> updateRatingBreakdown(
            @PathVariable UUID id, @Valid @RequestBody ProductRatingBreakdownRequest request) {
        return ResponseEntity.ok(ratingBreakdownService.update(id, request));
    }

    @DeleteMapping("/rating-breakdown/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a rating breakdown entry")
    public ResponseEntity<Void> deleteRatingBreakdown(@PathVariable UUID id) {
        ratingBreakdownService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/rating-breakdown")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a product's rating breakdown entries")
    public ResponseEntity<List<ProductRatingBreakdownResponse>> getRatingBreakdown(@PathVariable UUID productId) {
        return ResponseEntity.ok(ratingBreakdownService.getByProduct(productId));
    }

    // ===== Expert Review (one per product) =====

    @PutMapping("/{productId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create or replace a product's expert review")
    public ResponseEntity<ProductExpertReviewResponse> upsertExpertReview(
            @PathVariable UUID productId, @Valid @RequestBody ProductExpertReviewRequest request) {
        return ResponseEntity.ok(expertReviewService.upsert(productId, request));
    }

    @DeleteMapping("/{productId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a product's expert review")
    public ResponseEntity<Void> deleteExpertReview(@PathVariable UUID productId) {
        expertReviewService.delete(productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a product's expert review", description = "Returns 204 if none has been written yet.")
    public ResponseEntity<ProductExpertReviewResponse> getExpertReview(@PathVariable UUID productId) {
        return expertReviewService.getByProduct(productId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    // ===== FAQs =====

    @PostMapping("/{productId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a product")
    public ResponseEntity<ProductFaqResponse> addFaq(
            @PathVariable UUID productId, @Valid @RequestBody ProductFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqService.create(productId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a FAQ")
    public ResponseEntity<ProductFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody ProductFaqRequest request) {
        return ResponseEntity.ok(faqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        faqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a product's FAQs")
    public ResponseEntity<List<ProductFaqResponse>> getFaqs(@PathVariable UUID productId) {
        return ResponseEntity.ok(faqService.getByProduct(productId));
    }

    // ===== Reviews =====

    @PostMapping("/{productId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a review to a product", description = "Admin-curated - there is no public submission flow.")
    public ResponseEntity<ProductReviewResponse> addReview(
            @PathVariable UUID productId, @Valid @RequestBody ProductReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(productId, request));
    }

    @PutMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a review")
    public ResponseEntity<ProductReviewResponse> updateReview(
            @PathVariable UUID id, @Valid @RequestBody ProductReviewRequest request) {
        return ResponseEntity.ok(reviewService.update(id, request));
    }

    @DeleteMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a review")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List all of a product's reviews (admin)", description = "Includes hidden reviews - use the public endpoint for the storefront view.")
    public ResponseEntity<List<ProductReviewResponse>> getReviews(@PathVariable UUID productId) {
        return ResponseEntity.ok(reviewService.getAllByProduct(productId));
    }
}
