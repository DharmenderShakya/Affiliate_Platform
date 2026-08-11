package com.affiliate.service.controller;

import com.affiliate.service.dto.request.BrandExpertReviewRequest;
import com.affiliate.service.dto.request.BrandFaqRequest;
import com.affiliate.service.dto.request.BrandProsConsRequest;
import com.affiliate.service.dto.request.BrandRequest;
import com.affiliate.service.dto.request.BrandReviewRequest;
import com.affiliate.service.dto.response.BrandExpertReviewResponse;
import com.affiliate.service.dto.response.BrandFaqResponse;
import com.affiliate.service.dto.response.BrandProsConsResponse;
import com.affiliate.service.dto.response.BrandResponse;
import com.affiliate.service.dto.response.BrandReviewResponse;
import com.affiliate.service.service.BrandExpertReviewService;
import com.affiliate.service.service.BrandFaqService;
import com.affiliate.service.service.BrandProsConsService;
import com.affiliate.service.service.BrandReviewService;
import com.affiliate.service.service.BrandService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
@Tag(name = "Brands", description = "CMS brand management (logos, banners, and website links for product/affiliate brands)")
public class BrandController {

    private final BrandService brandService;
    private final BrandProsConsService prosConsService;
    private final BrandExpertReviewService expertReviewService;
    private final BrandReviewService reviewService;
    private final BrandFaqService faqService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create a brand",
            description = "Creates a new brand. If slug is omitted, it is generated from the name and made unique automatically. "
                    + "logoUrl/bannerUrl must be well-formed URLs pointing to an image file.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Brand created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or logo/banner URL is not a valid image URL"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BrandResponse> create(@Valid @RequestBody BrandRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(brandService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a brand",
            description = "Replaces a brand's details, including slug regeneration and logo/banner URL revalidation.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Brand updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or logo/banner URL is not a valid image URL"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Brand not found"),
            @ApiResponse(responseCode = "409", description = "Slug already in use")
    })
    public ResponseEntity<BrandResponse> update(@Parameter(description = "Brand id") @PathVariable UUID id,
                                                  @Valid @RequestBody BrandRequest request) {
        return ResponseEntity.ok(brandService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a brand")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Brand deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Brand not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Brand id") @PathVariable UUID id) {
        brandService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a brand by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Brand found"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role"),
            @ApiResponse(responseCode = "404", description = "Brand not found")
    })
    public ResponseEntity<BrandResponse> getById(@Parameter(description = "Brand id") @PathVariable UUID id) {
        return ResponseEntity.ok(brandService.getById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List all brands",
            description = "Returns a flat list of all brands ordered by display order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Brands returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Caller lacks a permitted role")
    })
    public ResponseEntity<List<BrandResponse>> getAll() {
        return ResponseEntity.ok(brandService.getAll());
    }

    // ===== Pros & Cons =====

    @PostMapping("/{brandId}/pros-cons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a pros/cons entry to a brand")
    public ResponseEntity<BrandProsConsResponse> addProsCons(
            @PathVariable UUID brandId, @Valid @RequestBody BrandProsConsRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prosConsService.create(brandId, request));
    }

    @PutMapping("/pros-cons/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a pros/cons entry")
    public ResponseEntity<BrandProsConsResponse> updateProsCons(
            @PathVariable UUID id, @Valid @RequestBody BrandProsConsRequest request) {
        return ResponseEntity.ok(prosConsService.update(id, request));
    }

    @DeleteMapping("/pros-cons/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a pros/cons entry")
    public ResponseEntity<Void> deleteProsCons(@PathVariable UUID id) {
        prosConsService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{brandId}/pros-cons")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a brand's pros/cons entries")
    public ResponseEntity<List<BrandProsConsResponse>> getProsCons(@PathVariable UUID brandId) {
        return ResponseEntity.ok(prosConsService.getByBrand(brandId));
    }

    // ===== Expert Review (one per brand) =====

    @PutMapping("/{brandId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Create or replace a brand's expert review")
    public ResponseEntity<BrandExpertReviewResponse> upsertExpertReview(
            @PathVariable UUID brandId, @Valid @RequestBody BrandExpertReviewRequest request) {
        return ResponseEntity.ok(expertReviewService.upsert(brandId, request));
    }

    @DeleteMapping("/{brandId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a brand's expert review")
    public ResponseEntity<Void> deleteExpertReview(@PathVariable UUID brandId) {
        expertReviewService.delete(brandId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{brandId}/expert-review")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "Get a brand's expert review", description = "Returns 204 if none has been written yet.")
    public ResponseEntity<BrandExpertReviewResponse> getExpertReview(@PathVariable UUID brandId) {
        return expertReviewService.getByBrand(brandId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    // ===== Reviews =====

    @PostMapping("/{brandId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a review to a brand", description = "Admin-curated - there is no public submission flow.")
    public ResponseEntity<BrandReviewResponse> addReview(
            @PathVariable UUID brandId, @Valid @RequestBody BrandReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(brandId, request));
    }

    @PutMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a review")
    public ResponseEntity<BrandReviewResponse> updateReview(
            @PathVariable UUID id, @Valid @RequestBody BrandReviewRequest request) {
        return ResponseEntity.ok(reviewService.update(id, request));
    }

    @DeleteMapping("/reviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a review")
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id) {
        reviewService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{brandId}/reviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List all of a brand's reviews (admin)", description = "Includes hidden reviews - use the public endpoint for the storefront view.")
    public ResponseEntity<List<BrandReviewResponse>> getReviews(@PathVariable UUID brandId) {
        return ResponseEntity.ok(reviewService.getAllByBrand(brandId));
    }

    // ===== FAQs =====

    @PostMapping("/{brandId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Add a FAQ to a brand")
    public ResponseEntity<BrandFaqResponse> addFaq(
            @PathVariable UUID brandId, @Valid @RequestBody BrandFaqRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(faqService.create(brandId, request));
    }

    @PutMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Update a FAQ")
    public ResponseEntity<BrandFaqResponse> updateFaq(
            @PathVariable UUID id, @Valid @RequestBody BrandFaqRequest request) {
        return ResponseEntity.ok(faqService.update(id, request));
    }

    @DeleteMapping("/faqs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR')")
    @Operation(summary = "Delete a FAQ")
    public ResponseEntity<Void> deleteFaq(@PathVariable UUID id) {
        faqService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{brandId}/faqs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN', 'EDITOR', 'VIEWER')")
    @Operation(summary = "List a brand's FAQs")
    public ResponseEntity<List<BrandFaqResponse>> getFaqs(@PathVariable UUID brandId) {
        return ResponseEntity.ok(faqService.getByBrand(brandId));
    }
}
