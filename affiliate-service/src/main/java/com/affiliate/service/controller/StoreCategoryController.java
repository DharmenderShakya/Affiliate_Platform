package com.affiliate.service.controller;

import com.affiliate.service.dto.response.CategoryResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.repository.ProductRepository;
import com.affiliate.service.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Unauthenticated storefront category list, used to populate the product
 * listing filter sidebar (category + sub-category, via parentId).
 */
@RestController
@RequestMapping("/store/categories")
@RequiredArgsConstructor
@Tag(name = "Storefront Categories", description = "Anonymous, active-only category list for affiliate-store")
public class StoreCategoryController {

    private final CategoryService categoryService;
    private final ProductRepository productRepository;

    @GetMapping
    @Operation(summary = "List storefront categories",
            description = "Flat list of active categories with live product counts, ordered by display order.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Categories returned")})
    public ResponseEntity<List<StoreCategorySummary>> list() {
        List<StoreCategorySummary> categories = categoryService.getAll().stream()
                .filter(CategoryResponse::active)
                .map(this::toSummary)
                .toList();
        return ResponseEntity.ok(categories);
    }

    private StoreCategorySummary toSummary(CategoryResponse category) {
        long productCount = productRepository.countByCategoryIdAndActiveTrueAndPublishedTrue(category.id());
        return new StoreCategorySummary(
                category.id(), category.name(), category.slug(), category.imageUrl(), category.parentId(), productCount);
    }
}
