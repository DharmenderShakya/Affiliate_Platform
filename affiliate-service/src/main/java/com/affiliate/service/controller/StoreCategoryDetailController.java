package com.affiliate.service.controller;

import com.affiliate.service.dto.response.CategoryFiltersResponse;
import com.affiliate.service.dto.response.ProductResponse;
import com.affiliate.service.dto.response.StoreCategorySummary;
import com.affiliate.service.service.StoreCategoryDetailService;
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

import java.math.BigDecimal;

/**
 * Unauthenticated single-category storefront endpoints backing the dynamic
 * Category Page (/category/:slug on the frontend) - distinct from the
 * existing plural StoreCategoryController (/store/categories), which only
 * lists categories for filter sidebars. This is the singular-path resource
 * the Category Page module was specified against.
 */
@RestController
@RequestMapping("/store/category")
@RequiredArgsConstructor
@Tag(name = "Storefront Category Detail", description = "Anonymous single-category summary, product listing and filter metadata")
public class StoreCategoryDetailController {

    private final StoreCategoryDetailService categoryDetailService;

    @GetMapping("/{slug}")
    @Operation(summary = "Get a category's storefront summary")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Category returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<StoreCategorySummary> getDetail(@PathVariable String slug) {
        return ResponseEntity.ok(categoryDetailService.getDetail(slug));
    }

    @GetMapping("/{slug}/products")
    @Operation(summary = "List a category's products", description = "Paginated, filterable product grid for the category page.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Products returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<Page<ProductResponse>> getProducts(
            @PathVariable String slug,
            @Parameter(description = "Free-text keyword matched against name/description/SKU") @RequestParam(required = false) String search,
            @Parameter(description = "Brand slug") @RequestParam(required = false) String brand,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Minimum star rating") @RequestParam(required = false) BigDecimal rating,
            @Parameter(description = "'in_stock' or 'out_of_stock'") @RequestParam(required = false) String availability,
            @Parameter(description = "Only products with an active discount") @RequestParam(required = false) Boolean discount,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean bestSeller,
            @Parameter(description = "Named sort key, e.g. price-asc, newest, rating") @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(categoryDetailService.getProducts(
                slug, search, brand, minPrice, maxPrice, rating, availability, discount, featured, trending, bestSeller,
                sort, page, size));
    }

    @GetMapping("/{slug}/filters")
    @Operation(summary = "Get filter-sidebar metadata for a category",
            description = "Brands, price range and sub-categories scoped to this category's live catalog.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Filters returned"),
            @ApiResponse(responseCode = "404", description = "Category not found or not active")
    })
    public ResponseEntity<CategoryFiltersResponse> getFilters(@PathVariable String slug) {
        return ResponseEntity.ok(categoryDetailService.getFilters(slug));
    }
}
